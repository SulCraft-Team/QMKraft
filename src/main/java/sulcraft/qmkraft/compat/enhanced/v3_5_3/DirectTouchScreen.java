package sulcraft.qmkraft.compat.enhanced.v3_5_3;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.touch.TouchPad;
import net.minecraft.client.Minecraft;

import sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin.TouchPadAccessor;

public final class DirectTouchScreen {

    private DirectTouchScreen() {}

    public static boolean active() {
        var mc = Minecraft.getInstance();

        if (mc == null
                || mc.gui == null
                || mc.gui.screen() == null
                || !TouchPad.active()) {
            return false;
        }

        var touch = TouchPadAccessor.sulbuttons$entity();

        return touch != null
            && Controlify.instance()
                .getCurrentController()
                .orElse(null) == touch;
    }
}
