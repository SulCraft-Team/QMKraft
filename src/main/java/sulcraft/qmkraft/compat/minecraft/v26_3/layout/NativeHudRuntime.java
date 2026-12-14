package sulcraft.qmkraft.compat.minecraft.v26_3.layout;

import java.util.Objects;
import sulcraft.qmkraft.core.input.TouchRuntime;

import java.util.function.BooleanSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class NativeHudRuntime {

    private static volatile BooleanSupplier activation =
        () -> false;

    private NativeHudRuntime() {}

    public static void setActivation(BooleanSupplier provider) {
        activation = Objects.requireNonNull(provider);
    }

    public static boolean active() {
        var visibility = sulcraft.qmkraft.core.WidgetRuntime.hudVisibility();

        if (!visibility.hudEnabled())
            return false;

        if (visibility.mode() ==
                sulcraft.qmkraft.core.input.HudVisibility.Mode.STREAM_DECK)
            return true;

        boolean nativeActive =
            TouchRuntime.ready()
            && TouchRuntime.hasTouchActivity();

        if (Boolean.getBoolean("qmkraft.nativeHudOnly"))
            return nativeActive;

        return nativeActive || activation.getAsBoolean();
    }

    public static void render(GuiGraphicsExtractor graphics) {
        var mc = Minecraft.getInstance();

        if (mc.player == null
                || mc.gui.screen() != null
                || mc.gui.overlay() != null
                || mc.gui.hud.isHidden()
                || !active())
            return;

        WidgetRenderer.render(graphics);
    }
}
