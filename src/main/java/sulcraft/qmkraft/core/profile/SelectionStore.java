package sulcraft.qmkraft.core.profile;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.*;

public final class SelectionStore {
    private static final Gson GSON =
        new GsonBuilder().setPrettyPrinting().create();

    public record Selection(String id, String layout) {}

    private final Path file;

    public SelectionStore(Path configDir) {
        this.file = configDir.resolve("selection.json");
    }

    public Selection load() throws IOException {
        if (Files.notExists(file)) {
            // Keep the legacy startup alias so customized "default" packs survive.
            // ProfileStore resolves a missing or stock placeholder to the factory.
            return new Selection("default", "gameplay");
        }

        if (Files.size(file) > 16384) {
            throw new IOException("Invalid selection file size");
        }

        try {
            var selection = GSON.fromJson(
                Files.readString(file), Selection.class
            );

            if (selection == null
                || selection.id() == null
                || selection.layout() == null
                || !ProfileValidator.validId(selection.id())) {
                throw new IOException("Invalid inputpack selection");
            }

            return selection;
        } catch (RuntimeException e) {
            throw new IOException("Invalid inputpack selection", e);
        }
    }

    public void save(String id, String layout)
        throws IOException {

        Files.createDirectories(file.getParent());

        var temp = Files.createTempFile(
            file.getParent(), ".selection-", ".tmp"
        );

        try {
            Files.writeString(
                temp,
                GSON.toJson(new Selection(id, layout)) + "\n"
            );

            Files.move(
                temp, file,
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            );
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
