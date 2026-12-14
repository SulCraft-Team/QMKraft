package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import java.util.Set;
import net.minecraft.client.Minecraft;

import sulcraft.qmkraft.core.FingerIdentity;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.input.TouchTracker;
import sulcraft.qmkraft.core.input.WidgetAvailability;
import sulcraft.qmkraft.compat.minecraft.v26_3.layout.HotbarGeometry;
import sulcraft.qmkraft.compat.minecraft.v26_3.layout.WidgetLayout;

public final class TouchOwnership {

    private static volatile Set<FingerIdentity> legacyClaims =
        Set.of();

    private TouchOwnership() {}

    public static void legacyClaims(Set<FingerIdentity> claims) {
        legacyClaims = Set.copyOf(claims);
    }

    public static void clearLegacyClaims() {
        legacyClaims = Set.of();
    }

    public static boolean reserved(TouchTracker.Finger finger) {
        var mc = Minecraft.getInstance();

        var identity = new FingerIdentity(
            finger.deviceId(),
            finger.fingerId()
        );

        if (NativeWorldGestureRuntime.blockedByScreen(finger))
            return true;

        if (NativeWidgetRouting.owns(finger))
            return true;

        if (legacyClaims.contains(identity))
            return true;

        if (WidgetRuntime.registry().owns(identity))
            return true;

        if (NativeJoystickRuntime.STICK.owns(finger))
            return true;

        var window = mc.getWindow();

        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        // Ownership depends on where the touch began,
        // never where the finger happens to be now.
        float x = finger.startX() * w;
        float y = finger.startY() * h;

        // Reserve the joystick before its next game tick.
        if (WidgetRuntime.hudVisibility().gameplayEnabled()
                && Math.hypot(
                x - h * 0.17f,
                y - h * 0.83f
            ) <= h * 0.11f)
            return true;

        if (NativeMenuButtons.contains(x, y, w, h))
            return true;

        var sneak = NativeButtonRuntime.sneakBounds(w, h);

        if (sneak != null && sneak.contains(x, y))
            return true;

        var jump = NativeButtonRuntime.jumpBounds(w, h);

        if (jump != null && jump.contains(x, y))
            return true;

        if (WidgetRuntime.hudVisibility().gameplayEnabled()
                && mc.player != null
                && !mc.player.isSpectator()
                && !mc.gui.hud.isHidden()) {

            if (NativeHotbarRuntime.slotAt(x, y, w, h) >= 0)
                return true;

            var inventory = HotbarGeometry.inventory(w, h);

            if (inventory != null
                    && inventory.contains(x, y))
                return true;

            var offhand = HotbarGeometry.offhand(w, h);

            if (offhand != null
                    && offhand.contains(x, y))
                return true;
        }

        // Available widgets reserve their geometry even
        // before the widget router processes the contact.
        var widgets = WidgetRuntime.registry().widgets();
        var geometry = WidgetLayout.resolve(widgets, w, h);

        for (var widget : widgets) {
            if (!WidgetAvailability.interactive(widget))
                continue;

            if (geometry.get(widget.id()).contains(x, y))
                return true;
        }

        return false;
    }
}
