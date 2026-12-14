package sulcraft.qmkraft.compat.bundlefix.v26_3;

import net.minecraft.client.input.MouseButtonEvent;

public interface BundlePanelAccess {

    boolean qmkraft$handleOpenPanel(MouseButtonEvent event);

    boolean qmkraft$consumePanelRelease(MouseButtonEvent event);

    void qmkraft$closeBundlePanel();
}
