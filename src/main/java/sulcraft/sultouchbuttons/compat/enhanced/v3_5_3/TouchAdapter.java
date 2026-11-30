package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3;

import dev.isxander.controlify.touch.TouchInput;
import dev.isxander.controlify.touch.TouchPad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import sulcraft.sultouchbuttons.core.*;
import sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin.TouchPadAccessor;

import java.util.List;

public final class TouchAdapter {
    private static final WidgetDefinition WIDGET =
        new WidgetDefinition(
            "prototype", "Ω",
            "controlify:change_perspective",
            0.045f, 0.08f, 0.09f
        );

    private static FingerIdentity owner;

    private static FingerIdentity identity(TouchInput.Finger f) {
        return new FingerIdentity(f.touchId(), f.fingerId());
    }

    public static boolean claim(TouchInput.Finger f) {
        if (owner != null || !TouchPad.active()) return false;

        var window = Minecraft.getInstance().getWindow();
        int w = window.getWidth();
        int h = window.getHeight();

        if (!WIDGET.contains(f.x() * w, f.y() * h, w, h))
            return false;

        var controller = TouchPadAccessor.sulbuttons$entity();
        if (controller == null) return false;

        var input = controller.input().orElse(null);
        if (input == null) return false;

        var binding = input.getBinding(
            Identifier.parse(WIDGET.action())
        );

        if (binding == null) return false;

        owner = identity(f);
        binding.fakePress();
        return true;
    }

    public static boolean owns(long touchId, long fingerId) {
        return new FingerIdentity(touchId, fingerId).equals(owner);
    }

    public static void update(List<TouchInput.Finger> fingers) {
        if (owner != null && fingers.stream()
                .noneMatch(f -> owner.equals(identity(f)))) {
            owner = null;
        }
    }

    public static void clear() {
        owner = null;
    }

    public static void render(GuiGraphicsExtractor graphics) {
        var mc = Minecraft.getInstance();
        if (!TouchPad.active() || mc.player == null) return;

        var window = mc.getWindow();
        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        int x = Math.round(WIDGET.x() * w);
        int y = Math.round(WIDGET.y() * h);
        int side = Math.max(12, Math.round(WIDGET.size() * h));

        graphics.fill(x, y, x + side, y + side, 0xC0AAAAAA);
        graphics.fill(x + 1, y + 1,
                      x + side - 1, y + side - 1,
                      owner != null ? 0xC0808080 : 0xA0202020);

        graphics.centeredText(
            mc.font, WIDGET.label(),
            x + side / 2,
            y + (side - 9) / 2,
            0xFFFFFFFF
        );
    }
}
