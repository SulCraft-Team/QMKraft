package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import net.minecraft.client.Minecraft;
import java.util.HashSet;
import java.util.Set;

import sulcraft.qmkraft.core.FingerIdentity;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.input.TouchTracker;
import sulcraft.qmkraft.core.input.TouchRuntime;

public final class NativeWidgetRouting {

    private static final boolean ENABLED =
        !sulcraft.qmkraft.compat.enhanced.EnhancedPresence.supported()
        || Boolean.getBoolean("qmkraft.nativeWidgetRouting");

    private NativeWidgetRouting() {}

    public static boolean enabled() {
        return ENABLED;
    }

    private static boolean available() {
        var mc = Minecraft.getInstance();

        return mc.player != null
            && mc.gui.screen() == null
            && mc.isWindowActive();
    }

    private static final WidgetInputRouter ROUTER =
        new WidgetInputRouter(
            new NativeBindingBackend(),
            NativeWidgetRouting::available,
            NativeWidgetRouting::available
        );

    private static boolean initialized;

    private static final Set<FingerIdentity> down =
        new HashSet<>();

    private record Contact(
        long device, long finger, long down
    ) {
        static Contact of(TouchTracker.Finger finger) {
            return new Contact(
                finger.deviceId(),
                finger.fingerId(),
                finger.downNanos()
            );
        }
    }

    private static final Set<Contact> ownedContacts =
        new HashSet<>();

    public static boolean owns(TouchTracker.Finger finger) {
        return ENABLED && ownedContacts.contains(Contact.of(finger));
    }

    public static void reset() {
        ownedContacts.clear();
        down.clear();

        if (ENABLED) {
            WidgetRuntime.registry().clearClaims();
            NativeWidgetOutput.clear();
        }
    }

    public static boolean route(TouchTracker.Event event) {
        if (!ENABLED)
            return false;

        initialize();

        if (!available()
                || !WidgetRuntime.hudVisibility().hudEnabled()) {
            reset();
            return false;
        }

        if (event.type() == TouchTracker.EventType.RESET) {
            reset();
            return false;
        }

        var finger = event.finger();

        var id = new FingerIdentity(
            finger.deviceId(),
            finger.fingerId()
        );

        boolean owned = owns(finger)
            || WidgetRuntime.registry().owns(id);

        switch (event.type()) {
            case DOWN -> {
                down.add(id);

                if (NativeWorldGestureRuntime.blockedByScreen(finger))
                    return true;

                owned = ROUTER.claim(
                    id, finger.startX(), finger.startY()
                );

                if (owned)
                    ownedContacts.add(Contact.of(finger));
            }

            case UP -> {
                down.remove(id);
                ownedContacts.remove(Contact.of(finger));
                ROUTER.update(down);
            }

            case CANCEL -> {
                reset();
            }

            case MOVE -> {}
            default -> {}
        }

        return owned;
    }

    public static void update() {
        if (!ENABLED)
            return;

        initialize();

        if (!available()
                || !WidgetRuntime.hudVisibility().hudEnabled()) {
            reset();
            return;
        }

        var snapshot = new HashSet<FingerIdentity>();

        for (var finger : TouchRuntime.tracker().snapshot()) {
            snapshot.add(new FingerIdentity(
                finger.deviceId(), finger.fingerId()
            ));
        }

        down.retainAll(snapshot);

        var contacts = new HashSet<Contact>();

        for (var finger : TouchRuntime.tracker().snapshot())
            contacts.add(Contact.of(finger));

        ownedContacts.retainAll(contacts);

        ROUTER.update(down);
    }

    public static void sampleOutput() {
        if (ENABLED)
            NativeWidgetOutput.update();
    }

    public static void initialize() {
        if (!ENABLED || initialized)
            return;

        initialized = true;
        ROUTER.activateBackend();

        Diagnostics.info(Category.COMPATIBILITY, "[QMKraft/Widgets] Native binding backend selected");
    }
}
