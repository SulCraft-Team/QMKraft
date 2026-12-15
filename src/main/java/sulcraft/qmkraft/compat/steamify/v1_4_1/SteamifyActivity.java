package sulcraft.qmkraft.compat.steamify.v1_4_1;

import net.minecraft.client.Minecraft;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.input.AutomaticHudMode;
import sulcraft.qmkraft.compat.minecraft.v26_3.input.HudModeTransitions;

public final class SteamifyActivity {

    private SteamifyActivity() {}

    public static void freshControllerInput() {
        sulcraft.qmkraft.compat.minecraft.v26_3.input
            .SdlTouchSource.controllerActivity();
        var mc = Minecraft.getInstance();

        if (mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive())
            return;

        var transition = WidgetRuntime.hudVisibility()
            .automaticActivity(
                AutomaticHudMode.Activity.CONTROLLER
            );

        if (transition.changed())
            HudModeTransitions.update();
    }
}
