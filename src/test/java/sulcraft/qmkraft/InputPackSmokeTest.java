package sulcraft.qmkraft;

import java.nio.file.*;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import sulcraft.qmkraft.core.profile.*;
import sulcraft.qmkraft.core.inputpack.*;

public final class InputPackSmokeTest {

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError(name);
        }

        System.out.println("PASS: " + name);
    }

    private static String metadata(String id, String name) {
        return """
            {
              "packFormat": 1,
              "id": "%s",
              "name": "%s",
              "description": "Gutenberg repository test",
              "authors": ["SulCraft Team"],
              "version": "1.0.0"
            }
            """.formatted(id, name);
    }

    private static ProfileDefinition profile(
        String id, String name
    ) {
        var original = DefaultProfile.create();

        return new ProfileDefinition(
            original.schemaVersion(),
            id,
            name,
            original.layouts()
        );
    }

    private static void zipEntry(
        ZipOutputStream zip,
        String name,
        String content
    ) throws Exception {

        zip.putNextEntry(new ZipEntry(name));

        zip.write(content.getBytes(
            java.nio.charset.StandardCharsets.UTF_8
        ));

        zip.closeEntry();
    }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory(
            "qmkraft-repository-test-"
        );

        var store = new ProfileStore(directory);
        var repository = store.repository();

        String legacyId = UUID.randomUUID().toString();
        String folderId = UUID.randomUUID().toString();
        String zipId = UUID.randomUUID().toString();

        store.save(profile(legacyId, "Legacy Test"), false);

        check(
            store.load(legacyId).name().equals("Legacy Test"),
            "Legacy JSON loading"
        );

        Path folder = Files.createDirectory(
            directory.resolve("Friendly Folder Name")
        );

        Files.writeString(
            folder.resolve("pack.json"),
            metadata(folderId, "Folder Test")
        );

        Files.writeString(
            folder.resolve("profile.json"),
            store.formatJson(
                profile(folderId, "Internal Profile Name")
            )
        );

        check(
            store.load(folderId).name().equals("Folder Test"),
            "Folder metadata owns friendly name"
        );

        Path renamed = directory.resolve("Renamed Folder");
        Files.move(folder, renamed);

        check(
            store.load(folderId).id().equals(folderId),
            "Folder rename preserves identity"
        );

        Path archive = directory.resolve("Portable Pack.zip");

        try (var zip = new ZipOutputStream(
                Files.newOutputStream(archive))) {

            zipEntry(
                zip, "pack.json",
                metadata(zipId, "ZIP Test")
            );

            zipEntry(
                zip, "profile.json",
                store.formatJson(profile(zipId, "ZIP Test"))
            );
        }

        check(
            store.load(zipId).name().equals("ZIP Test"),
            "ZIP loading"
        );

        check(
            repository.discover().size() == 3,
            "All three storage formats discovered"
        );

        boolean rejected = false;

        try {
            store.save(profile(zipId, "Modified ZIP"), true);
        } catch (java.io.IOException e) {
            rejected = true;
        }

        check(rejected, "ZIP editing rejected");

        String createdId = UUID.randomUUID().toString();

        repository.create(
            profile(createdId, "Created Pack")
        );

        check(
            repository.find(createdId).source().kind()
                == InputPackSource.Kind.DIRECTORY,
            "New inputpack uses directory format"
        );

        repository.rename(createdId, "Renamed Pack");

        check(
            store.load(createdId).name().equals("Renamed Pack"),
            "Metadata rename preserves identity"
        );

        String copyId = UUID.randomUUID().toString();

        repository.duplicate(
            zipId,
            profile(copyId, "Editable Copy")
        );

        check(
            repository.find(copyId).source().editable(),
            "ZIP duplication creates editable directory"
        );

        check(
            store.load(copyId).id().equals(copyId)
                && store.load(zipId).id().equals(zipId),
            "Duplication preserves original identity"
        );

        check(
            repository.find(copyId).metadata().authors()
                .equals(repository.find(zipId).metadata().authors()),
            "Duplication preserves authors"
        );

        Files.copy(
            archive,
            directory.resolve("Duplicate Pack.zip")
        );

        long conflicts = repository.discover().stream()
            .filter(entry -> zipId.equals(entry.id()))
            .filter(entry -> !entry.valid())
            .count();

        check(conflicts == 2, "Duplicate IDs detected");

        rejected = false;

        try {
            store.load(zipId);
        } catch (java.io.IOException e) {
            rejected = true;
        }

        check(rejected, "Conflicting pack activation rejected");

        System.out.println();
        var selectionDir = Files.createTempDirectory(
            "qmkraft-selection-test-"
        );

        var selectionStore = new SelectionStore(selectionDir);

        var manager = new ProfileManager(
            store, selectionStore
        );

        manager.select(legacyId, "gameplay");

        check(
            manager.activeId().equals(legacyId)
                && selectionStore.load().id().equals(legacyId),
            "Selection persisted and activated"
        );

        var originalRegistry =
            sulcraft.qmkraft.core.WidgetRuntime.registry();

        rejected = false;

        try {
            manager.select(folderId, "nonexistent");
        } catch (IllegalArgumentException e) {
            rejected = true;
        }

        check(
            rejected
                && manager.activeId().equals(legacyId)
                && selectionStore.load().id().equals(legacyId)
                && sulcraft.qmkraft.core.WidgetRuntime.registry()
                    == originalRegistry,
            "Invalid layout leaves selection and runtime untouched"
        );

        Path blocked = selectionDir.resolve("blocked");

        Files.writeString(blocked, "Not a directory");

        var blockedManager = new ProfileManager(
            store, new SelectionStore(blocked)
        );

        blockedManager.activate(legacyId, "gameplay");

        var beforeFailure =
            sulcraft.qmkraft.core.WidgetRuntime.registry();

        rejected = false;

        try {
            blockedManager.select(folderId, "gameplay");
        } catch (java.io.IOException e) {
            rejected = true;
        }

        check(
            rejected
                && blockedManager.activeId().equals(legacyId)
                && sulcraft.qmkraft.core.WidgetRuntime.registry()
                    == beforeFailure,
            "Disk write failure leaves runtime untouched"
        );

        manager.select(folderId, "gameplay");

        var restored = new ProfileManager(
            store, new SelectionStore(selectionDir)
        );

        restored.restoreSelection();

        check(
            restored.activeId().equals(folderId)
                && restored.activeLayout().equals("gameplay"),
            "Saved selection restored by new manager"
        );

        check(
            store.parseJson(store.readJson(createdId))
                .name().equals("Renamed Pack"),
            "Raw editor respects renamed metadata"
        );

        System.out.println("ALL REPOSITORY TESTS PASSED");
        System.out.println("Test directory: " + directory);
    }
}
