package sulcraft.qmkraft.core.profile;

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

    public ProfileStore(Path inputpacks) {
        this.profiles = inputpacks;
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

                    System.out.println(
                        "[QMKraft] Migrated inputpack: " + id
                    );
                } catch (Exception e) {
                    System.err.println(
                        "[QMKraft] Cannot migrate " + filename
                        + ": " + e.getMessage()
                    );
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
        var path = pathFor(id);

        if (Files.size(path) > MAX_BYTES) {
            throw new IOException("Profile exceeds size limit");
        }

        return Files.readString(path, StandardCharsets.UTF_8);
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

        var profile = read(pathFor(id));

        if (!id.equals(profile.id())) {
            throw new IOException(
                "Profile ID does not match filename"
            );
        }

        return profile;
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

        Files.createDirectories(profiles);

        var result =
            new java.util.ArrayList<ProfileEntry>();

        try (var files = Files.list(profiles)) {
            for (var file : files.toList()) {
                String filename =
                    file.getFileName().toString();

                if (!Files.isRegularFile(file)
                    || !filename.endsWith(".json")) {
                    continue;
                }

                String id = filename.substring(
                    0, filename.length() - 5
                );

                if (!ProfileValidator.validId(id)) {
                    continue;
                }

                try {
                    var profile = load(id);

                    result.add(new ProfileEntry(
                        id, profile.name(), null
                    ));
                } catch (Exception e) {
                    result.add(new ProfileEntry(
                        id, id, e.getMessage()
                    ));
                }
            }
        }

        result.sort(
            java.util.Comparator
                .comparing(
                    ProfileEntry::name,
                    String.CASE_INSENSITIVE_ORDER
                )
                .thenComparing(ProfileEntry::id)
        );

        return java.util.List.copyOf(result);
    }

    public ProfileDefinition loadOrCreateDefault()
        throws IOException {

        Files.createDirectories(profiles);

        if (Files.notExists(pathFor("default"))) {
            save(DefaultProfile.create(), false);
        }

        return load("default");
    }

    public void save(
        ProfileDefinition profile,
        boolean replace
    ) throws IOException {

        write(profile, pathFor(profile.id()), replace);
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
            original.layouts()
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
