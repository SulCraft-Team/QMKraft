package sulcraft.qmkraft.compat.fabric;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import net.fabricmc.loader.api.FabricLoader;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.compat.tweakeroo.v0_30_1.TweakerooStateProvider;

public final class OptionalStateProviders {
    private OptionalStateProviders() {}

    public static void register() {
        var mod = FabricLoader.getInstance()
            .getModContainer("tweakeroo");

        if (mod.isEmpty()) return;

        String version = mod.get().getMetadata()
            .getVersion().getFriendlyString();

        if (!version.equals("0.30.1")
                && !version.equals("0.30.1+mc26.3")) {
            Diagnostics.info(Category.COMPATIBILITY, "[QMKraft] Unsupported Tweakeroo state API: " + version);
            return;
        }

        try {
            WidgetRuntime.states().register(
                "tweakeroo", new TweakerooStateProvider()
            );

            Diagnostics.info(Category.COMPATIBILITY, "[QMKraft] Registered Tweakeroo state provider");
        } catch (ReflectiveOperationException |
                 RuntimeException | LinkageError error) {
            Diagnostics.error(Category.COMPATIBILITY, "[QMKraft] Tweakeroo state provider unavailable", error);
        }
    }
}
