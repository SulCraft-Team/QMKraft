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
        var global = new sulcraft.qmkraft.core.WidgetDefinition(
            "global_test", "Test", "controlify:use",
            "hold", 0f, 0f, 0.1f, 0.1f
        );

        var layerManager =
            new sulcraft.qmkraft.core.layer.LayerManager(
                java.util.List.of(), java.util.List.of(global)
            );

        layerManager.register(
            new sulcraft.qmkraft.core.layer.LayerManager.Layer(
                "test_layer", 100,
                java.util.Set.of("global_test"),
                java.util.List.of()
            )
        );

        layerManager.setPageLayers(java.util.Set.of("test_layer"));

        check(layerManager.resolve().contains(global),
            "Global widget survives page and layer hiding");

        var opacity =
            new sulcraft.qmkraft.core.appearance.OpacityOverride();

        opacity.execute("opacity_override");
        check(opacity.enabled(), "Opacity override enabled");

        opacity.execute("opacity_override");
        check(!opacity.enabled(), "Opacity override restored");

        opacity.execute("opacity_override");
        opacity.reset();
        check(!opacity.enabled(), "Opacity override reset");

        var continuous =
            sulcraft.qmkraft.core.gesture.GesturePolicy.ItemRole.CONTINUOUS_USE;
        var weapon =
            sulcraft.qmkraft.core.gesture.GesturePolicy.ItemRole.MELEE_WEAPON;
        var other =
            sulcraft.qmkraft.core.gesture.GesturePolicy.ItemRole.OTHER;

        check(
            sulcraft.qmkraft.core.gesture.GesturePolicy.resolve(
                weapon, continuous
            ) == sulcraft.qmkraft.core.gesture.GesturePolicy.Mode.HOLD_USE,
            "Gesture policy respects offhand fallback"
        );

        check(
            sulcraft.qmkraft.core.gesture.GesturePolicy.resolve(
                other, continuous
            ) == sulcraft.qmkraft.core.gesture.GesturePolicy.Mode.HOLD_ATTACK,
            "Gesture policy respects main-hand tool priority"
        );

        var doubleTap =
            new sulcraft.qmkraft.core.gesture.GestureSpec.Pattern(
                "..", null, "lock", null
            );

        var tripleTap =
            new sulcraft.qmkraft.core.gesture.GestureSpec.Pattern(
                "...", null, "unlock", null
            );

        var sequenceConfig =
            new sulcraft.qmkraft.core.gesture.GestureSpec(
                null, null, false,
                java.util.List.of(doubleTap, tripleTap)
            ).resolve(null);

        var recognizer =
            new sulcraft.qmkraft.core.gesture.GestureSequence(
                sequenceConfig
            );

        recognizer.press(0L, false);
        check(recognizer.release(50_000_000L) == null,
            "First tap waits for continuation");

        recognizer.press(170_000_000L, false);
        check(recognizer.release(220_000_000L) == null,
            "Double tap waits when triple tap is possible");

        check(recognizer.advance(519_000_000L) == null,
            "Adaptive timeout respects measured rhythm");

        check(doubleTap.equals(
                recognizer.advance(520_000_000L)),
            "Adaptive timeout executes completed double tap");

        recognizer.press(1_000_000_000L, false);
        recognizer.release(1_050_000_000L);
        recognizer.press(1_170_000_000L, false);
        recognizer.release(1_220_000_000L);
        recognizer.press(1_340_000_000L, false);

        check(tripleTap.equals(
                recognizer.release(1_390_000_000L)),
            "Unambiguous triple tap executes immediately");

        var morse =
            new sulcraft.qmkraft.core.gesture.GestureSpec.Pattern(
                ".-.", null, "lock", null
            );

        var mixed =
            new sulcraft.qmkraft.core.gesture.GestureSequence(
                new sulcraft.qmkraft.core.gesture.GestureSpec(
                    null, null, false, java.util.List.of(morse)
                ).resolve(null)
            );

        mixed.press(0L, false);
        mixed.release(50_000_000L);
        mixed.press(150_000_000L, false);

        check(mixed.advance(900_000_000L) == null,
            "Completion timeout suspended during long press");

        mixed.release(1_000_000_000L);
        mixed.press(1_100_000_000L, false);

        check(morse.equals(mixed.release(1_150_000_000L)),
            "Tap hold tap sequence recognized");

        var twenty =
            new sulcraft.qmkraft.core.gesture.GestureSpec.Pattern(
                ".".repeat(20), null, "lock", null
            );

        var many =
            new sulcraft.qmkraft.core.gesture.GestureSequence(
                new sulcraft.qmkraft.core.gesture.GestureSpec(
                    null, null, false, java.util.List.of(twenty)
                ).resolve(null)
            );

        sulcraft.qmkraft.core.gesture.GestureSpec.Pattern result = null;

        for (int i = 0; i < 20; i++) {
            long now = i * 150_000_000L;
            many.press(now, false);
            result = many.release(now + 50_000_000L);
        }

        check(twenty.equals(result),
            "Twenty-tap sequence recognized");

        var fixedTiming =
            new sulcraft.qmkraft.core.gesture.GestureTiming.Completion(
                "fixed", 400, null, null, null, false
            );

        var fixed =
            new sulcraft.qmkraft.core.gesture.GestureSequence(
                new sulcraft.qmkraft.core.gesture.GestureSpec(
                    null, fixedTiming, false,
                    java.util.List.of(doubleTap)
                ).resolve(null)
            );

        fixed.press(0L, false);
        fixed.release(50_000_000L);
        fixed.press(150_000_000L, false);

        check(fixed.release(200_000_000L) == null,
            "Immediate execution can be disabled");

        check(fixed.advance(599_000_000L) == null,
            "Fixed completion timeout not reached");

        check(doubleTap.equals(fixed.advance(600_000_000L)),
            "Fixed completion timeout executes gesture");

        fixed.press(1_000_000_000L, false);
        fixed.release(1_050_000_000L);
        fixed.reset();

        check(fixed.advance(2_000_000_000L) == null,
            "Cancelled gesture never executes");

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
            repository.discover().size() == 4,
            "All three user storage formats plus factory discovered"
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
