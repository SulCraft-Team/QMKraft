package sulcraft.qmkraft.compat.salt.v0_1_2;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public final class SaltCompatibility
        implements PreLaunchEntrypoint {

    @Override
    public void onPreLaunch() {
        var loader = FabricLoader.getInstance();

        var salt = loader.getModContainer(
            "salts_inventory_controlify"
        );

        var enhanced = loader.getModContainer(
            "controlify"
        );

        if (salt.isEmpty() || enhanced.isEmpty()) {
            return;
        }

        String saltVersion = salt.get()
            .getMetadata().getVersion().getFriendlyString();

        String enhancedVersion = enhanced.get()
            .getMetadata().getVersion().getFriendlyString();

        if (!saltVersion.equals("0.1.2")
            || !enhancedVersion.equals("3.5.3-3.6+mc26.3")) {

            System.out.println(
                "[QMKraft/Salt] Unsupported versions; skipping patch."
            );

            return;
        }

        TuckedGuidePatch.apply();
    }
}
