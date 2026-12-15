package sulcraft.qmkraft.core.profile;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import sulcraft.qmkraft.core.inputpack.InputPackRepository;
import sulcraft.qmkraft.core.inputpack.FactoryInputPack;
import sulcraft.qmkraft.core.inputpack.InputPackSource;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public final class ProfileStore {
    private static final long MAX_BYTES = 2 * 1024 * 1024;

    private static final Gson GSON = new GsonBuilder()
        .setPrettyPrinting()
        .disableHtmlEscaping()
        .setStrictness(Strictness.STRICT)
        .create();

    private final Path profiles;
    private final InputPackRepository repository;

    public ProfileStore(Path inputpacks) {
        this.profiles = inputpacks;
        this.repository = new InputPackRepository(
            inputpacks, this
        );
    }

    public InputPackRepository repository() {
        return repository;
    }

    public Path directory() {
        return profiles;
    }

    public void migrateLegacyProfiles(Path legacy)
        throws IOException {

        Files.createDirectories(profiles);

        if (!Files.isDirectory(legacy)) {
            return;
        }

        try (var files = Files.list(legacy)) {
            for (var source : files.toList()) {
                String filename = source.getFileName().toString();

                if (!Files.isRegularFile(
                        source, LinkOption.NOFOLLOW_LINKS)
                    || !filename.endsWith(".json")) {
                    continue;
                }

                String id = filename.substring(
                    0, filename.length() - 5
                );

                if (!ProfileValidator.validId(id)) {
                    continue;
                }

                Path destination = pathFor(id);

                if (Files.exists(destination)) {
                    continue;
                }

                try {
                    var profile = read(source);

                    if (!id.equals(profile.id())) {
                        throw new IOException(
                            "Profile ID does not match filename"
                        );
                    }

                    save(profile, false);

                    Diagnostics.info(Category.INPUTPACKS, "[QMKraft] Migrated inputpack: " + id);
                } catch (Exception e) {
                    Diagnostics.error(Category.INPUTPACKS, "[QMKraft] Cannot migrate " + filename
                        + ": " + e.getMessage());
                }
            }
        }
    }

    private Path pathFor(String id) {
        if (!ProfileValidator.validId(id)) {
            throw new IllegalArgumentException(
                "Invalid profile ID: " + id
            );
        }

        return profiles.resolve(id + ".json");
    }

    public ProfileDefinition parseJson(String json)
        throws IOException {

        if (json.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new IOException("Profile exceeds size limit");
        }

        try {
            var profile = GSON.fromJson(
                json, ProfileDefinition.class
            );

            ProfileValidator.validate(profile);
            return profile;
        } catch (RuntimeException e) {
            throw new IOException(
                "Invalid profile: " + e.getMessage(), e
            );
        }
    }

    public String formatJson(ProfileDefinition profile) {
        ProfileValidator.validate(profile);
        return GSON.toJson(profile) + "\n";
    }

    public String readJson(String id) throws IOException {
        var entry = repository.find(id);
        var bytes = entry.source().read(
            "profile.json", (int) MAX_BYTES
        );

        if (bytes == null) {
            throw new IOException("Missing profile.json");
        }

        String json = new String(
            bytes, StandardCharsets.UTF_8
        );

        if (entry.source().kind()
                != InputPackSource.Kind.LEGACY_JSON) {

            var document = GSON.fromJson(
                json, com.google.gson.JsonObject.class
            );

            document.addProperty("name", entry.name());

            return GSON.toJson(document) + "\n";
        }

        return json;
    }

    public ProfileDefinition read(Path source)
        throws IOException {

        if (Files.size(source) > MAX_BYTES) {
            throw new IOException("Profile exceeds size limit");
        }

        try (var reader = Files.newBufferedReader(
            source, StandardCharsets.UTF_8
        )) {
            var profile = GSON.fromJson(
                reader, ProfileDefinition.class
            );

            ProfileValidator.validate(profile);
            return profile;
        } catch (RuntimeException e) {
            throw new IOException(
                "Invalid profile: " + source, e
            );
        }
    }

    public ProfileDefinition load(String id)
        throws IOException {

        return repository.load(id);
    }

    public record ProfileEntry(
        String id,
        String name,
        String error
    ) {
        public boolean valid() {
            return error == null;
        }
    }

    public java.util.List<ProfileEntry> listProfiles()
        throws IOException {

        return repository.discover().stream()
            .map(entry -> new ProfileEntry(
                entry.id(),
                entry.name(),
                entry.error()
            ))
            .toList();
    }

    public ProfileDefinition loadOrCreateDefault()
        throws IOException {

        return load(FactoryInputPack.ID);
    }

    /** Do not rewrite selections or legacy files. Only recognize stock placeholders. */
    public String startupId(String selectedId, String layout) throws IOException {
        if (!"default".equals(selectedId) || !"gameplay".equals(layout))
            return selectedId;

        var entries = repository.discover();
        var legacy = entries.stream()
            .filter(entry -> "default".equals(entry.id())).toList();

        if (legacy.isEmpty()) {
            // A malformed legacy file must not be interpreted as absent.
            return Files.exists(pathFor("default"), LinkOption.NOFOLLOW_LINKS)
                ? selectedId : FactoryInputPack.ID;
        }

        if (legacy.size() != 1 || !legacy.getFirst().valid()
                || legacy.getFirst().source().kind() != InputPackSource.Kind.LEGACY_JSON)
            return selectedId;

        var original = load(selectedId);
        return (original.equals(DefaultProfile.create())
                || original.equals(DefaultProfile.prototype()))
            ? FactoryInputPack.ID : selectedId;
    }

    public void save(
        ProfileDefinition profile,
        boolean replace
    ) throws IOException {

        if (FactoryInputPack.ID.equals(profile.id()))
            throw new IOException("Factory inputpack is read-only. Duplicate first.");

        if (!replace) {
            boolean exists = repository.discover().stream()
                .anyMatch(entry ->
                    profile.id().equals(entry.id())
                );

            if (exists) {
                throw new IOException(
                    "Inputpack ID already exists: " + profile.id()
                );
            }

            write(profile, pathFor(profile.id()), false);
            return;
        }

        var entry = repository.find(profile.id());

        if (!entry.source().editable()) {
            throw new IOException(
                "Read-only inputpack. Duplicate first."
            );
        }

        Path destination;

        if (entry.source().kind()
            == InputPackSource.Kind.DIRECTORY) {

            if (!entry.name().equals(profile.name())) {
                throw new IOException(
                    "Container name must be edited in pack.json"
                );
            }

            destination = entry.source().path()
                .resolve("profile.json");

        } else {
            destination = entry.source().path();
        }

        write(profile, destination, true);
    }

    public void exportProfile(
        String id,
        Path destination
    ) throws IOException {

        write(load(id), destination, false);
    }

    public ProfileDefinition importProfile(
        Path source,
        String newId
    ) throws IOException {

        var original = read(source);

        var imported = new ProfileDefinition(
            original.schemaVersion(),
            newId,
            original.name(),
            original.layouts(),
            original.actionSounds(),
            original.gestureDefaults(),
            original.defaultVisibility()
        );

        save(imported, false);
        return imported;
    }

    private void write(
        ProfileDefinition profile,
        Path destination,
        boolean replace
    ) throws IOException {

        ProfileValidator.validate(profile);

        destination = destination.toAbsolutePath();
        var parent = destination.getParent();

        Files.createDirectories(parent);

        var temp = Files.createTempFile(
            parent, ".qmkraft-", ".tmp"
        );

        try {
            Files.writeString(
                temp,
                GSON.toJson(profile) + "\n",
                StandardCharsets.UTF_8
            );

            if (Files.size(temp) > MAX_BYTES) {
                throw new IOException(
                    "Profile exceeds size limit"
                );
            }

            if (replace) {
                Files.move(
                    temp,
                    destination,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                );
            } else {
                // Publish without overwriting an existing file.
                Files.createLink(destination, temp);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
