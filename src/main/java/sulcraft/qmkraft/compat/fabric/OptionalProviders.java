package sulcraft.qmkraft.compat.fabric;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import net.fabricmc.loader.api.FabricLoader;

import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.action.ActionProvider;

public final class OptionalProviders {

    private OptionalProviders() {}

    public static void register() {
        registerConfigDirectory();

        var keybindings =
            new sulcraft.qmkraft.compat.minecraft.v26_3
                .input.ModKeybindingDirectory();

        WidgetRuntime.actions().register(
            "keydirectory", keybindings
        );

        WidgetRuntime.collections().register(
            "mods/keybinds", keybindings
        );

        Diagnostics.info(Category.COMPATIBILITY, "[QMKraft] Registered native keybinding directory");

        WidgetRuntime.actions().register(
            "minecraft",
            new sulcraft.qmkraft.compat.minecraft.v26_3.MinecraftActionProvider()
        );

        Diagnostics.info(Category.COMPATIBILITY, "[QMKraft] Registered Minecraft action provider");

        register(
            "effortlessbuilding",
            "4.3",
            "sulcraft.qmkraft.compat.effortlessbuilding.v4_3.EffortlessBuildingProvider"
        );
    }

    private static void registerConfigDirectory() {
        try {
            var directory =
                new sulcraft.qmkraft.compat.modmenu.ModConfigDirectory();

            WidgetRuntime.actions().register("modmenu", directory);
            WidgetRuntime.collections().register(
                "mods/configs", directory
            );

            Diagnostics.info(Category.COMPATIBILITY, "[QMKraft] Registered native configuration directory");
        } catch (RuntimeException | LinkageError error) {
            Diagnostics.error(Category.COMPATIBILITY, "[QMKraft] Configuration directory unavailable", error);
        }
    }

    private static void register(
        String modId,
        String version,
        String implementation
    ) {
        var mod = FabricLoader.getInstance()
            .getModContainer(modId)
            .orElse(null);

        if (mod == null) return;

        String installed = mod.getMetadata()
            .getVersion().getFriendlyString();

        if (!version.equals(installed)) {
            Diagnostics.info(Category.COMPATIBILITY, "[QMKraft] Unsupported " + modId
                + " version: " + installed);
            return;
        }

        try {
            var provider = Class.forName(implementation)
                .asSubclass(ActionProvider.class)
                .getDeclaredConstructor()
                .newInstance();

            WidgetRuntime.actions().register(modId, provider);

            Diagnostics.info(Category.COMPATIBILITY, "[QMKraft] Registered provider: "
                + modId + " " + installed);

        } catch (ReflectiveOperationException
                | RuntimeException | LinkageError error) {

            Diagnostics.error(Category.COMPATIBILITY, "[QMKraft] Failed to load provider: " + modId, error);
        }
    }
}
