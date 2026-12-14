package sulcraft.qmkraft.compat.minecraft.v26_3.layout;

import sulcraft.qmkraft.core.input.TouchRuntime;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeJoystickRuntime;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.input.HudVisibility;

public final class JoystickRenderer {

    private JoystickRenderer() {}

    public static void render(GuiGraphicsExtractor graphics) {
        var mc = Minecraft.getInstance();

        if (mc.player == null || mc.gui.screen() != null)
            return;

        if (!WidgetRuntime.hudVisibility().gameplayEnabled())
            return;

        var stick = NativeJoystickRuntime.STICK;
        var state = stick.state();

        boolean held = stick.ownsFinger();

        if (!WidgetRuntime.hudVisibility().visible(
                HudVisibility.Policy.AUTO,
                null, null, held))
            return;

        var window = mc.getWindow();

        int h = window.getGuiScaledHeight();

        int radius = Math.max(4, Math.round(h * 0.11f));

        int cx = held
            ? Math.round(stick.anchorX())
            : Math.round(h * 0.17f);

        int cy = held
            ? Math.round(stick.anchorY())
            : Math.round(h * 0.83f);

        var visual = stick.visualPosition(
            TouchRuntime.tracker().snapshot(),
            window.getGuiScaledWidth(),
            window.getGuiScaledHeight()
        );

        int thumbX = cx + Math.round(visual.x() * radius);
        int thumbY = cy + Math.round(visual.y() * radius);

        circle(graphics, cx, cy, radius, 0x50888888);

        circle(graphics, cx, cy,
            Math.max(1, radius - 2), 0x60333333);

        int thumbRadius = Math.max(3, radius / 3);

        circle(graphics, thumbX, thumbY, thumbRadius,
            state.sprint() ? 0xE0FFFFFF : 0xB0CCCCCC);

        circle(graphics, thumbX, thumbY,
            Math.max(1, thumbRadius - 2), 0xB0666666);
    }

    private static void circle(
        GuiGraphicsExtractor graphics,
        int cx, int cy, int r, int color
    ) {
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.sqrt(r * r - dy * dy);

            graphics.fill(
                cx - dx, cy + dy,
                cx + dx + 1, cy + dy + 1,
                color
            );
        }
    }
}
