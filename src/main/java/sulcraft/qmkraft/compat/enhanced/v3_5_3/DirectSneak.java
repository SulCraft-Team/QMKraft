package sulcraft.qmkraft.compat.enhanced.v3_5_3;

import dev.isxander.controlify.touch.TouchPad;
import dev.isxander.controlify.touch.TouchMode;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin.TouchPadAccessor;

public final class DirectSneak {
    private DirectSneak() {}

    public static boolean enabled() {
        return TouchPad.active()
            && TouchPadAccessor.sulbuttons$mode() != TouchMode.DPAD
            && WidgetRuntime.nativeGestures().supports("sneak");
    }

    public static boolean pressed() {
        return WidgetRuntime.nativeGestures()
            .pressedOrLocked("sneak");
    }
}
