package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import sulcraft.qmkraft.core.input.TouchRuntime;

import java.util.Set;

import net.minecraft.client.Minecraft;

import sulcraft.qmkraft.core.FingerIdentity;
import sulcraft.qmkraft.core.WidgetRuntime;

public final class NativeButtonRuntime {

    private NativeButtonRuntime() {}

    public record Bounds(int x, int y, int side) {

        public boolean contains(float px, float py) {
            return px >= x && px < x + side
                && py >= y && py < y + side;
        }
    }

    public static Bounds jumpBounds(int width, int height) {
        return buttonBounds("jump", width, height, 4.159f);
    }

    public static Bounds sneakBounds(int width, int height) {
        return buttonBounds("sneak", width, height, 2.7045f);
    }

    private static Bounds buttonBounds(
        String id, int width, int height, float bottomOffset
    ) {
        if (!sulcraft.qmkraft.core.WidgetRuntime.hudVisibility().gameplayEnabled())
            return null;

        var control = WidgetRuntime.nativeControl(id);

        if (control != null && !control.isVisible())
            return null;

        float size = control != null && control.size() != null
            ? control.size() : 0.12f;

        int side = Math.max(12, Math.round(height * size));

        side = Math.min(side, Math.min(width, height));

        int x;
        int y;

        if (control != null && control.size() != null) {
            x = Math.round(width * control.x());
            y = Math.round(height * control.y());
        } else {
            x = Math.round(width - side * 1.25f);
            y = Math.round(height - side * bottomOffset);
        }

        x = Math.max(0, Math.min(x, width - side));
        y = Math.max(0, Math.min(y, height - side));

        return new Bounds(x, y, side);
    }

    public static boolean reservesSneak(
        float normalizedX, float normalizedY
    ) {
        var mc = Minecraft.getInstance();

        if (mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive())
            return false;

        var window = mc.getWindow();

        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        var bounds = sneakBounds(w, h);

        return bounds != null
            && bounds.contains(
                normalizedX * w,
                normalizedY * h
            );
    }

    public static void update() {
        NativeMenuButtons.update();
        NativeHotbarRuntime.update();

        var mc = Minecraft.getInstance();

        if (!WidgetRuntime.hudVisibility().gameplayEnabled()) {
            NativeHeldKeys.clearGameplay();
            WidgetRuntime.nativeGestures().clear();
            return;
        }

        if (mc.player == null ||
            mc.gui.screen() != null ||
            !mc.isWindowActive()) {

            NativeHeldKeys.clear();
            WidgetRuntime.nativeGestures().clear();
            return;
        }

        var window = mc.getWindow();

        int width = window.getGuiScaledWidth();
        int height = window.getGuiScaledHeight();

        var jumpBounds = jumpBounds(width, height);
        var sneakBounds = sneakBounds(width, height);

        boolean jump = false;

        var sneakFingers =
            new java.util.HashSet<FingerIdentity>();

        for (var finger : TouchRuntime.tracker().snapshot()) {
            if (NativeWorldGestureRuntime.blockedByScreen(finger)
                    || NativeWidgetRouting.owns(finger))
                continue;

            if (NativeJoystickRuntime.STICK.owns(finger))
                continue;

            var identity = new FingerIdentity(
                finger.deviceId(),
                finger.fingerId()
            );

            if (WidgetRuntime.registry().owns(identity))
                continue;

            float x = finger.startX() * width;
            float y = finger.startY() * height;

            if (jumpBounds != null
                    && jumpBounds.contains(x, y)) {
                jump = true;
                continue;
            }

            if (sneakBounds != null
                    && sneakBounds.contains(x, y)) {
                sneakFingers.add(identity);
            }
        }

        boolean sneak = !sneakFingers.isEmpty();

        var gestures = WidgetRuntime.nativeGestures();

        if (gestures.supports("sneak")) {
            gestures.update(
                java.util.Map.of("sneak", sneakFingers),
                System.nanoTime()
            );

            sneak = sneakBounds != null
                && gestures.pressedOrLocked("sneak");
        }

        var held = new java.util.HashSet<String>();

        if (jump) held.add("key.jump");
        if (sneak) held.add("key.sneak");

        NativeHeldKeys.replace(held);
    }
}
