package sulcraft.qmkraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.profile.ProfileManager;
import sulcraft.qmkraft.compat.fabric.ProfileCommands;
import sulcraft.qmkraft.core.profile.DefaultProfile;
import sulcraft.qmkraft.core.profile.ProfileStore;

public final class QMKraft implements ClientModInitializer {

    private static ProfileManager manager;

    public static ProfileManager profiles() {
        return manager;
    }

    @Override
    public void onInitializeClient() {
        var configDir = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("qmkraft");

        sulcraft.qmkraft.core.settings.InputSettings.initialize(configDir);

        sulcraft.qmkraft.compat.minecraft.v26_3.input
            .HudModeKeys.register();

        var loader = FabricLoader.getInstance();

        if (!loader.isModLoaded("qmcontainers")) {
            sulcraft.qmkraft.compat.bundlefix.api
                .BundleFixRuntime.install(
                    new sulcraft.qmkraft.compat.fabric.bundlefix
                        .QMKraftBundleHost()
                );
        }


        var store = new ProfileStore(
            loader.getGameDir().resolve("inputpacks")
        );

        try {
            store.migrateLegacyProfiles(
                loader.getConfigDir()
                    .resolve("sultouchbuttons")
                    .resolve("profiles")
            );
        } catch (Exception e) {
            System.err.println(
                "[QMKraft] Inputpack migration failed: "
                + e.getMessage()
            );
        }

        manager = new ProfileManager(
            store,
            new sulcraft.qmkraft.core.profile.SelectionStore(
                configDir
            )
        );
        ProfileCommands.register(manager);
        sulcraft.qmkraft.compat.fabric.OptionalProviders.register();
        sulcraft.qmkraft.compat.fabric.OptionalStateProviders.register();



        try {
            store.loadOrCreateDefault();

            try {
                manager.restoreSelection();
            } catch (Exception e) {
                System.err.println(
                    "[QMKraft] Cannot restore selection: "
                    + e.getMessage()
                );

                manager.activate("default", "gameplay");
            }

            var profile = store.load(manager.activeId());

            System.out.println(
                "[QMKraft] Loaded profile: "
                + profile.name()
            );
        } catch (Exception e) {
            System.err.println(
                "[QMKraft] Profile loading failed: "
                + e.getMessage()
            );

            e.printStackTrace();

            WidgetRuntime.activate(
                DefaultProfile.create(),
                "gameplay"
            );

            System.err.println(
                "[QMKraft] Using in-memory defaults. "
                + "Existing profile has not been overwritten."
            );
        }
    }
}
