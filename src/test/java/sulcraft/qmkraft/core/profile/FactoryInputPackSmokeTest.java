package sulcraft.qmkraft.core.profile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;

import sulcraft.qmkraft.core.inputpack.FactoryInputPack;
import sulcraft.qmkraft.core.inputpack.InputPackSource;

public final class FactoryInputPackSmokeTest {
    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        System.out.println("PASS: " + label);
    }

    @FunctionalInterface
    private interface Checked {
        void run() throws Exception;
    }

    private static void rejects(Checked task, String label) throws Exception {
        boolean rejected = false;
        try {
            task.run();
        } catch (IOException expected) {
            rejected = true;
        }
        check(rejected, label);
    }

    private static ProfileDefinition copy(ProfileDefinition original, String id,
                                          String name) {
        return new ProfileDefinition(
            original.schemaVersion(), id, name, original.layouts(),
            original.actionSounds(), original.gestureDefaults(),
            original.defaultVisibility()
        );
    }

    public static void main(String[] args) throws Exception {
        Path game = Files.createTempDirectory("qmkraft-factory-test-");
        Path directory = game.resolve("inputpacks");
        var store = new ProfileStore(directory);
        var repository = store.repository();
        String id = FactoryInputPack.ID;

        var entry = repository.find(id);
        check(entry.valid() && entry.source().kind() == InputPackSource.Kind.BUNDLED
            && !entry.source().editable(), "Factory is valid and read-only");
        check(entry.metadata().packFormat() == 1
            && entry.metadata().version().equals("1.0.1"), "Versioned metadata");
        var original = store.loadOrCreateDefault();
        check(original.id().equals(id), "Factory is the normal default");
        check(repository.discover().size() == 1, "Fresh repository lists factory");
        try (var files = Files.list(directory)) {
            check(files.count() == 0, "Factory is never extracted to user packs");
        }

        var gameplay = original.layouts().get("gameplay");
        var ids = gameplay.widgets().stream()
            .map(ProfileDefinition.Widget::id)
            .collect(java.util.stream.Collectors.toSet());
        check(ids.equals(Set.of("perspective", "swap", "pick_block", "drop_item",
            "debug_radial", "mods", "sprint", "sneak_toggle", "auto_eat",
            "smart_eating")), "Home contains only approved controls");
        var camera = gameplay.widgets().stream()
            .filter(w -> w.id().equals("perspective")).findFirst().orElseThrow();
        check(camera.action().id().equals("keybinding:key.togglePerspective")
            && camera.position().x() == 0.015f && camera.position().y() == 0.045f
            && camera.appearance().width() == 0.068f,
            "Camera retains position and uses native binding");
        check(gameplay.nativeControls().keySet().equals(Set.of("sneak","pause","use",
            "attack","chat","sprint","close","jump"))
            && gameplay.nativeControls().get("sneak").gestures() != null,
            "Native control geometry and sneak gesture preserved");
        check(gameplay.globalWidgets().stream().map(ProfileDefinition.Widget::id)
            .collect(java.util.stream.Collectors.toSet())
            .equals(Set.of("global_opacity","fallback_attack","fallback_use")),
            "Global controls retained without mod HUD");
        check(gameplay.pages().keySet().equals(Set.of(
            "home","mods","mods/configs","mods/keybinds","debug")),
            "Only standalone pages retained");
        for (var layer : gameplay.layers().values()) {
            check(Set.copyOf(layer.hide()).equals(ids), "Page hides home controls");
        }
        var widgets = new java.util.ArrayList<>(gameplay.widgets());
        widgets.addAll(gameplay.globalWidgets());
        gameplay.layers().values().forEach(l -> widgets.addAll(l.widgets()));
        check(widgets.stream().filter(w -> w.action().type().equals("binding"))
            .allMatch(w -> w.action().id().startsWith("keybinding:")),
            "No Enhanced binding dependency");
        sulcraft.qmkraft.core.WidgetRuntime.prepare(original, "gameplay");
        check(true, "Factory profile prepares for native runtime");

        var raw = entry.source().read("profile.json", 2 * 1024 * 1024);
        var icon = repository.readIcon(entry);
        var docs = repository.readDocumentation(entry);
        check(icon != null && icon.length > 33 && docs != null && docs.length > 0,
            "Factory icon and README available");
        rejects(() -> store.save(original, true), "Factory profile editing rejected");
        rejects(() -> store.save(original, false), "Reserved legacy import rejected");
        rejects(() -> repository.create(original), "Reserved directory creation rejected");
        rejects(() -> repository.rename(id, "No"), "Factory metadata editing rejected");

        // A user pack that happens to use reserved ID is preserved, not preferred.
        Path collision = directory.resolve(id + ".json");
        Files.writeString(collision, store.formatJson(copy(original, id, "A collision")));
        byte[] before = Files.readAllBytes(collision);
        check(repository.discover().stream().anyMatch(e ->
            id.equals(e.id()) && !e.valid() && e.source().path().equals(collision)),
            "Conflicting factory ID reported without removing user file");
        check(store.load(id).name().equals("QMKraft Default")
            && Arrays.equals(Files.readAllBytes(collision), before),
            "Factory remains selectable; conflicting user file untouched");

        var duplicate = copy(original, "editable-copy", "Editable copy");
        repository.duplicate(id, duplicate);
        var copied = repository.find(duplicate.id());
        check(copied.source().editable()
            && Arrays.equals(icon, repository.readIcon(copied))
            && Arrays.equals(docs, repository.readDocumentation(copied)),
            "Duplicating preserves icon and README in editable folder");
        repository.rename(duplicate.id(), "My layout");
        check(store.load(duplicate.id()).name().equals("My layout")
            && Arrays.equals(raw, entry.source().read("profile.json", 2 * 1024 * 1024)),
            "Editing duplicate leaves bundled bytes unchanged");

        var selector = new SelectionStore(game.resolve("config"));
        var manager = new ProfileManager(store, selector);
        manager.restoreSelection();
        check(manager.activeId().equals(id) && Files.notExists(game.resolve("config/selection.json")),
            "Fresh startup selects factory without writing a selection");
        manager.select(duplicate.id(), "gameplay");
        byte[] selection = Files.readAllBytes(game.resolve("config/selection.json"));
        manager.restoreSelection();
        check(manager.activeId().equals(duplicate.id())
            && Arrays.equals(selection, Files.readAllBytes(game.resolve("config/selection.json"))),
            "Explicit existing selection preserved");

        store.save(DefaultProfile.create(), false);
        Path legacy = directory.resolve("default.json");
        byte[] old = Files.readAllBytes(legacy);
        selector.save("default", "gameplay");
        manager.restoreSelection();
        check(manager.activeId().equals(id) && Arrays.equals(old, Files.readAllBytes(legacy)),
            "Stock empty legacy default redirected without modifying file");
        store.save(DefaultProfile.prototype(), true);
        byte[] prototype = Files.readAllBytes(legacy);
        manager.restoreSelection();
        check(manager.activeId().equals(id)
            && Arrays.equals(prototype, Files.readAllBytes(legacy)),
            "Historical prototype redirected without modifying file");
        var custom = copy(DefaultProfile.prototype(), "default", "Personal layout");
        store.save(custom, true);
        byte[] customized = Files.readAllBytes(legacy);
        manager.restoreSelection();
        check(manager.activeId().equals("default")
            && Arrays.equals(customized, Files.readAllBytes(legacy)),
            "Customized legacy default remains selected and unchanged");

        // Malformed legacy and valid custom default containers are not auto-migrated.
        Path malformed = game.resolve("malformed");
        var broken = new ProfileStore(malformed);
        Files.createDirectories(malformed);
        Files.writeString(malformed.resolve("default.json"), "{bad");
        check(broken.startupId("default", "gameplay").equals("default"),
            "Malformed legacy default not silently migrated");
        Path container = game.resolve("custom-container");
        var other = new ProfileStore(container);
        other.repository().create(DefaultProfile.create());
        check(other.startupId("default", "gameplay").equals("default"),
            "Explicit legacy default directory remains selected");

        System.out.println("ALL FACTORY INPUTPACK TESTS PASSED");
    }
}
