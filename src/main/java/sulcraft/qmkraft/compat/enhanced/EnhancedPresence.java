package sulcraft.qmkraft.compat.enhanced;

import net.fabricmc.loader.api.FabricLoader;

public final class EnhancedPresence {

    private EnhancedPresence() {}

    public static boolean supported() {
        return FabricLoader.getInstance()
            .getModContainer("controlify")
            .map(mod -> mod.getMetadata()
                .getVersion().getFriendlyString()
                .equals("3.5.3-3.6+mc26.3"))
            .orElse(false);
    }
}
