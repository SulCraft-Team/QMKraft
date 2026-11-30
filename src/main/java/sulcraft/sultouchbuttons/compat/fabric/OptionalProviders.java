package sulcraft.sultouchbuttons.compat.fabric;

import net.fabricmc.loader.api.FabricLoader;

import sulcraft.sultouchbuttons.core.WidgetRuntime;
import sulcraft.sultouchbuttons.core.action.ActionProvider;

public final class OptionalProviders {

    private OptionalProviders() {}

    public static void register() {
        WidgetRuntime.actions().register(
            "minecraft",
            new sulcraft.sultouchbuttons.compat.minecraft.v26_3.MinecraftActionProvider()
        );

        System.out.println(
            "[QMKraft] Registered Minecraft action provider"
        );

        register(
            "effortlessbuilding",
            "4.3",
            "sulcraft.sultouchbuttons.compat.effortlessbuilding.v4_3.EffortlessBuildingProvider"
        );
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
            System.out.println(
                "[QMKraft] Unsupported " + modId
                + " version: " + installed
            );
            return;
        }

        try {
            var provider = Class.forName(implementation)
                .asSubclass(ActionProvider.class)
                .getDeclaredConstructor()
                .newInstance();

            WidgetRuntime.actions().register(modId, provider);

            System.out.println(
                "[QMKraft] Registered provider: "
                + modId + " " + installed
            );

        } catch (ReflectiveOperationException
                | RuntimeException | LinkageError error) {

            System.err.println(
                "[QMKraft] Failed to load provider: " + modId
            );

            error.printStackTrace();
        }
    }
}
