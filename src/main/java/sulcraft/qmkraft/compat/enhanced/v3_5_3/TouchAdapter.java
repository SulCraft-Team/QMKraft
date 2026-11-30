package sulcraft.qmkraft.compat.enhanced.v3_5_3;

import dev.isxander.controlify.touch.TouchInput;
import dev.isxander.controlify.touch.TouchPad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import sulcraft.qmkraft.core.*;
import sulcraft.qmkraft.compat.minecraft.v26_3.audio.MinecraftWidgetAudio;
import sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin.TouchPadAccessor;

import java.util.HashSet;
import java.util.List;

public final class TouchAdapter {
    private static FingerIdentity identity(TouchInput.Finger f) {
        return new FingerIdentity(f.touchId(), f.fingerId());
    }

    public static boolean claim(TouchInput.Finger f) {
        if (!TouchPad.active()) return false;

        var finger = identity(f);

        if (WidgetRuntime.registry().owns(finger)) return true;

        var window = Minecraft.getInstance().getWindow();
        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        float px = f.x() * w;
        float py = f.y() * h;

        var widgets = WidgetRuntime.registry().widgets();

        // Last rendered widget gets first hit-test priority.
        for (int i = widgets.size() - 1; i >= 0; i--) {
            var widget = widgets.get(i);

            if (!widget.resolve(w, h).contains(px, py))
                continue;

            if (WidgetRuntime.registry().isPressed(widget.id()))
                continue;

            if (widget.isPageAction()) {
                if (WidgetRuntime.registry()
                        .claim(finger, widget.id())) {
                    if (WidgetRuntime.navigate(widget.action())) {
                        MinecraftWidgetAudio.play(widget.sound());
                    }
                    return true;
                }

                continue;
            }

            if (widget.isLayerAction()) {
                if (WidgetRuntime.registry()
                        .claim(finger, widget.id())) {
                    WidgetRuntime.toggleLayer(widget.action());
                    MinecraftWidgetAudio.play(widget.sound());
                    WidgetRuntime.registry().acknowledge(widget.id());
                    return true;
                }

                continue;
            }

            if (widget.isProviderAction()) {
                if (WidgetRuntime.registry()
                        .claim(finger, widget.id())) {
                    if (WidgetRuntime.actions()
                            .execute(widget.action())) {
                        MinecraftWidgetAudio.play(widget.sound());
                        WidgetRuntime.registry().acknowledge(widget.id());
                    }
                    return true;
                }

                continue;
            }

            var controller = TouchPadAccessor.sulbuttons$entity();
            if (controller == null) return false;

            var input = controller.input().orElse(null);
            if (input == null) return false;

            var binding = input.getBinding(
                Identifier.parse(widget.action())
            );

            if (binding == null) continue;

            if (WidgetRuntime.registry().claim(finger, widget.id())) {
                MinecraftWidgetAudio.play(widget.sound());
                if ("tap".equals(widget.mode())) {
                    binding.fakePress();
                    WidgetRuntime.registry().acknowledge(widget.id());
                }
                return true;
            }
        }

        return false;
    }

    public static boolean owns(long touchId, long fingerId) {
        return WidgetRuntime.registry().owns(
            new FingerIdentity(touchId, fingerId)
        );
    }

    public static void update(List<TouchInput.Finger> fingers) {
        var down = new HashSet<FingerIdentity>();

        for (var finger : fingers) {
            down.add(identity(finger));
        }

        WidgetRuntime.registry().retainFingers(down);
    }

    public static void clear() {
        CustomKeyCleanup.releaseAll();
        WidgetRuntime.registry().clearClaims();
    }

    private static int withOpacity(int argb, float opacity) {
        int alpha = Math.round((argb >>> 24) * opacity);
        return (argb & 0x00FFFFFF) | (alpha << 24);
    }

    public static void render(GuiGraphicsExtractor graphics) {
        var mc = Minecraft.getInstance();
        if (!TouchPad.active() || mc.player == null) return;

        var window = mc.getWindow();
        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        for (var widget : WidgetRuntime.registry().widgets()) {
            boolean available =
                widget.isPageAction()
                    ? WidgetRuntime.canNavigate(widget.action())
                    : !widget.isProviderAction()
                        || WidgetRuntime.actions()
                            .isAvailable(widget.action());

            var externalState = widget.state() == null
                ? null
                : WidgetRuntime.states().read(widget.state());

            boolean active = available && (
                externalState == null
                    ? WidgetRuntime.isActive(widget)
                    : externalState ==
                        sulcraft.qmkraft.core.state.FeatureState.ACTIVE
            );

            boolean stateAvailable = externalState !=
                sulcraft.qmkraft.core.state.FeatureState.UNAVAILABLE;

            boolean pressed =
                WidgetRuntime.registry().isPressed(widget.id());

            boolean pulsing =
                WidgetRuntime.registry().isPulsing(widget.id());

            var visual = widget.style().resolve(
                widget.label(),
                widget.opacity(),
                available && stateAvailable,
                active,
                pressed,
                pulsing
            );

            float opacity = visual.opacity();

            if (opacity <= 0.0f) continue;

            var bounds = widget.resolve(w, h);

            int x = bounds.x();
            int y = bounds.y();

            graphics.fill(
                x, y,
                x + bounds.width(),
                y + bounds.height(),
                withOpacity(0xC0AAAAAA, opacity)
            );

            graphics.fill(
                x + 1, y + 1,
                x + bounds.width() - 1,
                y + bounds.height() - 1,
                withOpacity(
                    visual.highlighted()
                        ? 0xC0808080 : 0xA0202020,
                    opacity
                )
            );

            graphics.centeredText(
                mc.font, visual.label(),
                bounds.centerX(),
                bounds.centerY() - 4,
                withOpacity(0xFFFFFFFF, opacity)
            );
        }
    }
}
