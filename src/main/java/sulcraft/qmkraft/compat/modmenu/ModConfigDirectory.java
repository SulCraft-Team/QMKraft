package sulcraft.qmkraft.compat.modmenu;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import java.util.*;
import sulcraft.qmkraft.core.settings.GeneratedGrid;

import java.lang.reflect.Constructor;
import net.minecraft.client.gui.screens.Screen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import sulcraft.qmkraft.core.WidgetDefinition;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.action.ActionProvider;
import sulcraft.qmkraft.core.collection.CollectionProvider;

public final class ModConfigDirectory
        implements CollectionProvider, ActionProvider {

    private List<Integer> pageStarts() {
        return sulcraft.qmkraft.compat.minecraft.v26_3
            .layout.WidgetLayout.pageStarts(
                entries.stream().map(Entry::name).toList()
            );
    }

    private record NativeFactory(
        Constructor<? extends Screen> constructor,
        boolean takesParent
    ) {
        Screen create(Screen parent)
                throws ReflectiveOperationException {

            if (takesParent)
                return constructor.newInstance(parent);

            return constructor.newInstance(false);
        }
    }

    private final Map<String, NativeFactory> nativeFactories =
        new HashMap<>();

    public ModConfigDirectory() {

        registerNative(
            "controlify",
            "dev.isxander.controlify.gui.screen.ControlifySettingsScreen",
            Screen.class,
            true
        );

        registerNative(
            "inventoryhud",
            "dlovin.inventoryhud.gui.config.InventoryConfigScreen",
            boolean.class,
            false
        );
    }

    private void registerNative(
        String id,
        String className,
        Class<?> parameter,
        boolean takesParent
    ) {
        if (!FabricLoader.getInstance().isModLoaded(id))
            return;

        try {
            var type = Class.forName(
                className, false,
                ModConfigDirectory.class.getClassLoader()
            ).asSubclass(Screen.class);

            var constructor = type.getConstructor(parameter);

            nativeFactories.put(
                id,
                new NativeFactory(constructor, takesParent)
            );

            Diagnostics.info(Category.COMPATIBILITY, "[QMKraft/Configs] Native factory: " + id);

        } catch (ReflectiveOperationException
                | RuntimeException | LinkageError error) {

            Diagnostics.error(Category.COMPATIBILITY, "[QMKraft/Configs] Native factory unavailable: "
                + id + " — " + error);
        }
    }

    private boolean hasConfig(String id) {

        if ("qmkraft".equals(id) || "minecraft".equals(id))
            return true;


        if (nativeFactories.containsKey(id))
            return true;

        if (!FabricLoader.getInstance().isModLoaded("modmenu"))
            return false;

        try {
            return ModMenuConfigBridge.hasConfig(id);
        } catch (RuntimeException | LinkageError error) {
            return false;
        }
    }

    private Screen createConfig(String id, Screen parent) {

        if ("qmkraft".equals(id)) {
            return new sulcraft.qmkraft.gui.QMKraftOptionsScreen(
                parent,
                sulcraft.qmkraft.QMKraft.profiles()
            );
        }

        if ("minecraft".equals(id)) {
            return new net.minecraft.client.gui.screens.options.OptionsScreen(
                parent,
                Minecraft.getInstance().options
            );
        }


        var factory = nativeFactories.get(id);

        if (factory != null) {
            try {
                return factory.create(parent);
            } catch (ReflectiveOperationException
                    | RuntimeException | LinkageError error) {

                Diagnostics.error(Category.COMPATIBILITY, "[QMKraft/Configs] Failed to open " + id, error);
            }
        }

        if (FabricLoader.getInstance().isModLoaded("modmenu")) {
            try {
                return ModMenuConfigBridge.create(id, parent);
            } catch (RuntimeException | LinkageError error) {
                sulcraft.qmkraft.core.diagnostics.Diagnostics.warn(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.COMPATIBILITY, "Could not open ModMenu configuration: " + id, error);
            }
        }

        return null;
    }


    private record Entry(String id, String name) {}

    private List<Entry> entries = List.of();
    private int page;

    @Override
    public void reset() {
        page = 0;

        entries = FabricLoader.getInstance().getAllMods()
            .stream()
            .map(mod -> mod.getMetadata())
            .filter(meta -> hasConfig(meta.getId()))
            .map(meta -> new Entry(meta.getId(), meta.getName()))
            .sorted(
                Comparator.comparing(
                    Entry::name, String.CASE_INSENSITIVE_ORDER
                ).thenComparing(Entry::id)
            )
            .toList();
    }

    private WidgetDefinition button(
        String id, String label, String action,
        float x, float y, float width
    ) {
        return new WidgetDefinition(
            id, label, "modmenu:" + action, "tap",
            x, y, width, 0.065f, 0.65f, "provider"
        );
    }

    @Override
    public List<WidgetDefinition> widgets() {
        var result = new ArrayList<WidgetDefinition>();

        var starts = pageStarts();

        page = Math.min(page, starts.size() - 1);

        int start = starts.get(page);

        int end = page + 1 < starts.size()
            ? starts.get(page + 1)
            : entries.size();

        for (int i = start; i < end; i++) {
            var entry = entries.get(i);
            int slot = i - start;

            result.add(button(
                "config_" + entry.id(),
                entry.name(),
                "config/" + entry.id(),
                0.015f + (slot % 2) * 0.19f,
                0.115f + (slot / 2) * 0.075f,
                0.26f
            ));
        }

        if (page > 0) {
            result.add(button(
                "config_previous", "Previous",
                "previous", 0.015f, 0.425f, 0.14f
            ));
        }

        if (end < entries.size()) {
            result.add(button(
                "config_next", "Next",
                "next", 0.205f, 0.425f, 0.14f
            ));
        }

        result.add(button(
            "config_grid", GeneratedGrid.label(),
            "grid", 0.015f, 0.595f, 0.14f
        ));

        return List.copyOf(result);
    }

    @Override
    public boolean supports(String action) {
        return action.equals("grid")
            || action.equals("previous")
            || action.equals("next")
            || action.startsWith("config/");
    }

    @Override
    public boolean isAvailable(String action) {

        if (action.equals("grid"))
            return GeneratedGrid.editable();

        if (action.equals("previous")) return page > 0;

        if (action.equals("next"))
            return page + 1 < pageStarts().size();

        return action.startsWith("config/")
            && hasConfig(action.substring(7));
    }

    @Override
    public void execute(String action) {
        if (!isAvailable(action)) return;

        if (action.equals("grid")) {
            GeneratedGrid.toggle();
            WidgetRuntime.refreshCollections();
            return;
        }

        if (action.equals("previous") || action.equals("next")) {
            page += action.equals("next") ? 1 : -1;
            WidgetRuntime.refreshCollections();
            return;
        }

        var minecraft = Minecraft.getInstance();

        var screen = createConfig(
            action.substring(7), minecraft.gui.screen()
        );

        if (screen != null)
            minecraft.gui.setScreen(screen);
    }

    @Override
    public boolean isActive(String action) {
        return false;
    }
}
