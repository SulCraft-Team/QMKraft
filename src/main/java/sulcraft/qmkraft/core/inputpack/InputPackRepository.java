package sulcraft.qmkraft.core.inputpack;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

import sulcraft.qmkraft.core.profile.ProfileDefinition;
import sulcraft.qmkraft.core.profile.ProfileStore;
import sulcraft.qmkraft.core.profile.ProfileValidator;

public final class InputPackRepository {

    private static final int METADATA_LIMIT = 64 * 1024;
    private static final int PROFILE_LIMIT = 2 * 1024 * 1024;
    private static final int ICON_LIMIT = 4 * 1024 * 1024;
    private static final int README_LIMIT = 256 * 1024;

    private static final Gson GSON = new GsonBuilder()
        .setPrettyPrinting()
        .setStrictness(Strictness.STRICT)
        .create();

    public record Entry(
        InputPackSource source,
        InputPackMetadata metadata,
        String error
    ) {
        public boolean valid() {
            return error == null
                && metadata != null
                && metadata.compatible();
        }

        public String id() {
            return metadata == null ? null : metadata.id();
        }

        public String name() {
            return metadata == null || metadata.name() == null
                || metadata.name().isBlank()
                ? source.path().getFileName().toString()
                : metadata.name();
        }

        public Entry withError(String message) {
            return new Entry(source, metadata, message);
        }
    }

    private final Path directory;
    private final ProfileStore codec;

    public InputPackRepository(
        Path directory,
        ProfileStore codec
    ) {
        this.directory = directory;
        this.codec = codec;
    }

    public Path directory() {
        return directory;
    }

    public List<Entry> discover() throws IOException {
        Files.createDirectories(directory);

        var entries = new ArrayList<Entry>();
        entries.add(inspect(FactoryInputPack.source(directory)));

        try (var files = Files.list(directory)) {
            for (Path path : files.toList()) {
                var source = identify(path);

                if (source != null) {
                    var entry = inspect(source);
                    if (FactoryInputPack.ID.equals(entry.id())) {
                        entry = entry.withError(
                            "Reserved factory inputpack ID: " + entry.id()
                        );
                    }
                    entries.add(entry);
                }
            }
        }

        var counts = new HashMap<String, Integer>();

        for (var entry : entries) {
            if (entry.id() != null && !FactoryInputPack.ID.equals(entry.id())) {
                counts.merge(entry.id(), 1, Integer::sum);
            }
        }

        for (int i = 0; i < entries.size(); i++) {
            var entry = entries.get(i);

            if (entry.id() != null
                && counts.getOrDefault(entry.id(), 0) > 1) {
                entries.set(i, entry.withError(
                    "Duplicate inputpack ID: " + entry.id()
                ));
            }
        }

        entries.sort(
            Comparator.comparing(
                Entry::name,
                String.CASE_INSENSITIVE_ORDER
            ).thenComparing(
                entry -> entry.source().path().toString()
            )
        );

        return List.copyOf(entries);
    }

    private InputPackSource identify(Path path) {
        String filename = path.getFileName().toString();

        if (filename.startsWith(".")) return null;

        if (Files.isDirectory(
                path, LinkOption.NOFOLLOW_LINKS)) {
            return new InputPackSource(
                path, InputPackSource.Kind.DIRECTORY
            );
        }

        if (!Files.isRegularFile(
                path, LinkOption.NOFOLLOW_LINKS)) {
            return null;
        }

        String lower = filename.toLowerCase(Locale.ROOT);

        if (lower.endsWith(".zip")) {
            return new InputPackSource(
                path, InputPackSource.Kind.ZIP
            );
        }

        if (lower.endsWith(".json")) {
            return new InputPackSource(
                path, InputPackSource.Kind.LEGACY_JSON
            );
        }

        return null;
    }

    private Entry inspect(InputPackSource source) {
        InputPackMetadata metadata = null;

        try {
            if (source.kind()
                == InputPackSource.Kind.LEGACY_JSON) {

                var profile = readProfile(source);

                metadata = new InputPackMetadata(
                    1,
                    profile.id(),
                    profile.name(),
                    "Legacy JSON inputpack",
                    List.of(),
                    ""
                );

                String filename =
                    source.path().getFileName().toString();

                if (!filename.equals(profile.id() + ".json")) {
                    throw new IOException(
                        "Legacy filename does not match ID"
                    );
                }

            } else {
                byte[] bytes = source.read(
                    "pack.json", METADATA_LIMIT
                );

                if (bytes == null) {
                    throw new IOException("Missing pack.json");
                }

                metadata = GSON.fromJson(
                    new String(bytes, StandardCharsets.UTF_8),
                    InputPackMetadata.class
                );

                validateMetadata(metadata);
                if (source.kind() == InputPackSource.Kind.BUNDLED
                        && !FactoryInputPack.ID.equals(metadata.id())) {
                    throw new IOException("Invalid factory inputpack identity");
                }

                if (!metadata.compatible()) {
                    return new Entry(
                        source, metadata,
                        "Unsupported inputpack format: "
                            + metadata.packFormat()
                    );
                }

                var profile = readProfile(source);

                if (!metadata.id().equals(profile.id())) {
                    throw new IOException(
                        "Metadata and profile IDs differ"
                    );
                }

                // Container metadata owns the display name.
            }

            return new Entry(source, metadata, null);

        } catch (IOException | RuntimeException e) {
            return new Entry(
                source, metadata,
                e.getMessage() == null
                    ? "Invalid inputpack"
                    : e.getMessage()
            );
        }
    }

    private static void validateMetadata(
        InputPackMetadata metadata
    ) throws IOException {

        if (metadata == null
            || !ProfileValidator.validId(metadata.id())
            || metadata.name() == null
            || metadata.name().isBlank()
            || metadata.name().length() > 128
            || metadata.description().length() > 2048
            || metadata.authors().size() > 32
            || metadata.version().length() > 64) {
            throw new IOException("Invalid pack metadata");
        }

        for (String author : metadata.authors()) {
            if (author.length() > 128) {
                throw new IOException("Invalid author name");
            }
        }
    }

    private ProfileDefinition readProfile(
        InputPackSource source
    ) throws IOException {

        byte[] bytes = source.read(
            "profile.json", PROFILE_LIMIT
        );

        if (bytes == null) {
            throw new IOException("Missing profile.json");
        }

        return codec.parseJson(
            new String(bytes, StandardCharsets.UTF_8)
        );
    }

    public Entry find(String id) throws IOException {
        for (var entry : discover()) {
            if (Objects.equals(id, entry.id())) {
                if (FactoryInputPack.ID.equals(id)
                        && entry.source().kind() != InputPackSource.Kind.BUNDLED)
                    continue;
                if (!entry.valid()) {
                    throw new IOException(entry.error());
                }

                return entry;
            }
        }

        throw new IOException("Inputpack not found: " + id);
    }

    public ProfileDefinition load(String id)
        throws IOException {

        var entry = find(id);
        var profile = readProfile(entry.source());

        if (!id.equals(profile.id())) {
            throw new IOException(
                "Inputpack changed during loading"
            );
        }

        return new ProfileDefinition(
            profile.schemaVersion(),
            profile.id(),
            entry.name(),
            profile.layouts(),
            profile.actionSounds(),
            profile.gestureDefaults(),
            profile.defaultVisibility()
        );
    }

    public void create(ProfileDefinition profile)
        throws IOException {

        createContainer(
            profile,
            new InputPackMetadata(
                1, profile.id(), profile.name(),
                "", List.of(), "1.0.0"
            ),
            null, null
        );
    }

    public void duplicate(
        String sourceId,
        ProfileDefinition copy
    ) throws IOException {

        var source = find(sourceId);
        var original = source.metadata();

        var metadata = new InputPackMetadata(
            1,
            copy.id(),
            copy.name(),
            original.description(),
            original.authors(),
            original.version()
        );

        createContainer(
            copy, metadata, readIcon(source),
            source.source().kind() == InputPackSource.Kind.BUNDLED
                ? readDocumentation(source) : null
        );
    }

    private void createContainer(
        ProfileDefinition profile,
        InputPackMetadata metadata,
        byte[] icon,
        byte[] documentation
    ) throws IOException {

        ProfileValidator.validate(profile);
        if (FactoryInputPack.ID.equals(profile.id()))
            throw new IOException("Reserved factory inputpack ID");
        validateMetadata(metadata);

        if (!profile.id().equals(metadata.id())) {
            throw new IOException("Pack identity mismatch");
        }

        if (discover().stream().anyMatch(
                entry -> profile.id().equals(entry.id()))) {
            throw new IOException("Inputpack ID already exists");
        }

        String json = codec.formatJson(profile);

        if (json.getBytes(StandardCharsets.UTF_8).length
                > PROFILE_LIMIT) {
            throw new IOException("Profile exceeds size limit");
        }

        Path destination = directory.resolve(profile.id());

        if (Files.exists(
                destination, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Destination already exists");
        }

        Path staging = Files.createTempDirectory(
            directory, ".qmkraft-create-"
        );

        try {
            Files.writeString(
                staging.resolve("pack.json"),
                GSON.toJson(metadata) + "\n"
            );

            Files.writeString(
                staging.resolve("profile.json"), json
            );

            if (icon != null) {
                Files.write(
                    staging.resolve("pack.png"), icon
                );
            }

            if (documentation != null) {
                Files.write(staging.resolve("README.md"), documentation);
            }

            Files.move(staging, destination);

        } finally {
            if (Files.isDirectory(staging)) {
                Files.deleteIfExists(staging.resolve("README.md"));
                Files.deleteIfExists(staging.resolve("pack.png"));
                Files.deleteIfExists(staging.resolve("pack.json"));
                Files.deleteIfExists(staging.resolve("profile.json"));
                Files.deleteIfExists(staging);
            }
        }
    }

    public void updateMetadata(InputPackMetadata metadata)
        throws IOException {

        validateMetadata(metadata);

        if (!metadata.compatible()) {
            throw new IOException("Unsupported pack format");
        }

        var entry = find(metadata.id());

        if (entry.source().kind()
                != InputPackSource.Kind.DIRECTORY) {
            throw new IOException(
                "Metadata editing requires a directory inputpack"
            );
        }

        Path folder = entry.source().path();

        Path temp = Files.createTempFile(
            folder, ".metadata-", ".tmp"
        );

        try {
            Files.writeString(
                temp, GSON.toJson(metadata) + "\n"
            );

            if (Files.size(temp) > METADATA_LIMIT) {
                throw new IOException("Metadata exceeds size limit");
            }

            Files.move(
                temp, folder.resolve("pack.json"),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            );
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public void rename(String id, String name)
        throws IOException {

        var metadata = find(id).metadata();

        updateMetadata(new InputPackMetadata(
            metadata.packFormat(),
            id,
            name,
            metadata.description(),
            metadata.authors(),
            metadata.version()
        ));
    }

    public byte[] readDocumentation(Entry entry) throws IOException {
        return entry.source().read("README.md", README_LIMIT);
    }

    public byte[] readIcon(Entry entry) throws IOException {
        return entry.source().read("pack.png", ICON_LIMIT);
    }
}
