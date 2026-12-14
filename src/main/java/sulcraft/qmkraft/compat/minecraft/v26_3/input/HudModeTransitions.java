package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import java.util.HashSet;

import sulcraft.qmkraft.core.FingerIdentity;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.input.HudVisibility;
import sulcraft.qmkraft.core.input.TouchRuntime;

public final class HudModeTransitions {

    private static HudVisibility.Mode previous;

    private static Runnable compatibilityCleanup = () -> {};

    public static void setCompatibilityCleanup(Runnable cleanup) {
        compatibilityCleanup = java.util.Objects.requireNonNull(cleanup);
    }

    private HudModeTransitions() {}

    public static void update() {
        var current = WidgetRuntime.hudVisibility().mode();

        if (previous == current)
            return;

        if (previous == null) {
            previous = current;
            return;
        }

        var old = previous;
        previous = current;

        var contacts = new HashSet<FingerIdentity>();

        for (var finger : TouchRuntime.tracker().snapshot()) {
            contacts.add(new FingerIdentity(
                finger.deviceId(),
                finger.fingerId()
            ));
        }

        NativeWorldGestureRuntime.screenBoundary();
        NativeHotbarRuntime.screenBoundary();

        compatibilityCleanup.run();

        NativeJoystickRuntime.STICK.clear();
        NativeHeldKeys.clear();
        NativeWidgetOutput.clear();

        WidgetRuntime.nativeGestures().clear();
        WidgetRuntime.registry().quarantine(contacts);

        TouchOwnership.clearLegacyClaims();

        System.out.println(
            "[QMKraft/HUD] " + old + " -> " + current
            + "; quarantined contacts=" + contacts.size()
        );
    }
}
