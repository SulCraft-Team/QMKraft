package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3;

import dev.isxander.controlify.touch.TouchInput;
import dev.isxander.controlify.touch.TouchPad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import sulcraft.sultouchbuttons.core.*;
import sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin.TouchPadAccessor;

import java.util.HashSet;
import java.util.List;

public final class TouchAdapter {
    private static final WidgetRegistry REGISTRY =
        new WidgetRegistry();

    static {
        REGISTRY.register(new WidgetDefinition(
            "prototype", "Ω",
            "controlify:change_perspective",
            0.045f, 0.08f, 0.09f
        ));

        REGISTRY.register(new WidgetDefinition(
            "prototype_second", "Ψ",
            "controlify:change_perspective",
            0.045f, 0.19f, 0.09f
        ));
    }

    private static FingerIdentity identity(TouchInput.Finger f) {
        return new FingerIdentity(f.touchId(), f.fingerId());
    }

    public static boolean claim(TouchInput.Finger f) {
        if (!TouchPad.active()) return false;

        var finger = identity(f);

        if (REGISTRY.owns(finger)) return true;

        var window = Minecraft.getInstance().getWindow();
        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        float px = f.x() * w;
        float py = f.y() * h;

        var widgets = REGISTRY.widgets();

        // Last rendered widget gets first hit-test priority.
        for (int i = widgets.size() - 1; i >= 0; i--) {
            var widget = widgets.get(i);

            if (!widget.resolve(w, h).contains(px, py))
                continue;

            if (REGISTRY.isPressed(widget.id()))
                continue;

            var controller = TouchPadAccessor.sulbuttons$entity();
            if (controller == null) return false;

            var input = controller.input().orElse(null);
            if (input == null) return false;

            var binding = input.getBinding(
                Identifier.parse(widget.action())
            );

            if (binding == null) continue;

            if (REGISTRY.claim(finger, widget.id())) {
                binding.fakePress();
                return true;
            }
        }

        return false;
    }

    public static boolean owns(long touchId, long fingerId) {
        return REGISTRY.owns(
            new FingerIdentity(touchId, fingerId)
        );
    }

    public static void update(List<TouchInput.Finger> fingers) {
        var down = new HashSet<FingerIdentity>();

        for (var finger : fingers) {
            down.add(identity(finger));
        }

        REGISTRY.retainFingers(down);
    }

    public static void clear() {
        REGISTRY.clearClaims();
    }

    public static void render(GuiGraphicsExtractor graphics) {
        var mc = Minecraft.getInstance();
        if (!TouchPad.active() || mc.player == null) return;

        var window = mc.getWindow();
        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        for (var widget : REGISTRY.widgets()) {
            var bounds = widget.resolve(w, h);

            int x = bounds.x();
            int y = bounds.y();

            graphics.fill(
                x, y,
                x + bounds.width(),
                y + bounds.height(),
                0xC0AAAAAA
            );

            graphics.fill(
                x + 1, y + 1,
                x + bounds.width() - 1,
                y + bounds.height() - 1,
                REGISTRY.isPressed(widget.id())
                    ? 0xC0808080 : 0xA0202020
            );

            graphics.centeredText(
                mc.font, widget.label(),
                bounds.centerX(),
                bounds.centerY() - 4,
                0xFFFFFFFF
            );
        }
    }
}
