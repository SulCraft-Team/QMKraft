package sulcraft.sultouchbuttons;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import sulcraft.sultouchbuttons.core.WidgetRuntime;
import sulcraft.sultouchbuttons.core.profile.ProfileManager;
import sulcraft.sultouchbuttons.compat.fabric.ProfileCommands;
import sulcraft.sultouchbuttons.core.profile.DefaultProfile;
import sulcraft.sultouchbuttons.core.profile.ProfileStore;

public final class SulTouchButtons implements ClientModInitializer {

    private static ProfileManager manager;

    public static ProfileManager profiles() {
        return manager;
    }

    @Override
    public void onInitializeClient() {
        var configDir = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("sultouchbuttons");

        var store = new ProfileStore(configDir);

        manager = new ProfileManager(store);
        ProfileCommands.register(manager);
        sulcraft.sultouchbuttons.compat.fabric.OptionalProviders.register();



        try {
            var profile = store.loadOrCreateDefault();

            WidgetRuntime.activate(profile, "gameplay");

            System.out.println(
                "[SulTouchButtons] Loaded profile: "
                + profile.name()
            );
        } catch (Exception e) {
            System.err.println(
                "[SulTouchButtons] Profile loading failed: "
                + e.getMessage()
            );

            e.printStackTrace();

            WidgetRuntime.activate(
                DefaultProfile.create(),
                "gameplay"
            );

            System.err.println(
                "[SulTouchButtons] Using in-memory defaults. "
                + "Existing profile has not been overwritten."
            );
        }
    }
}
