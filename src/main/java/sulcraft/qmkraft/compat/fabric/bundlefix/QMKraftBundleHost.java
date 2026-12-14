package sulcraft.qmkraft.compat.fabric.bundlefix;

import sulcraft.qmkraft.core.input.TouchRuntime;

import sulcraft.qmkraft.compat.bundlefix.api.BundleFixHost;
import sulcraft.qmkraft.core.settings.InputSettings;
import sulcraft.qmkraft.core.settings.InputSettings.Option;


/**
 * Connects embedded BundleFix to QMKraft services.
 */
public final class QMKraftBundleHost implements BundleFixHost {

    @Override
    public boolean isEnabled() {
        return InputSettings.current().get(Option.BUNDLE_FIX);
    }

    @Override
    public boolean touchPressed() {
        return TouchRuntime.touchMousePressed();
    }
}
