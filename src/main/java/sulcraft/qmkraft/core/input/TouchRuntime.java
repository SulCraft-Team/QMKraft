package sulcraft.qmkraft.core.input;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import java.util.Objects;
import java.util.Set;

public final class TouchRuntime {

    private static volatile TouchBackend backend;

    private static final TouchTracker EMPTY =
        new TouchTracker();

    private TouchRuntime() {}

    public static synchronized void register(
        TouchBackend provider
    ) {
        Objects.requireNonNull(provider);

        if (backend == provider) return;

        if (backend != null)
            throw new IllegalStateException(
                "Touch backend already registered: "
                + backend.id()
            );

        backend = provider;

        Diagnostics.info(Category.COMPATIBILITY, "[QMKraft/Touch] Backend: "
            + provider.id()
            + " capabilities="
            + provider.capabilities());
    }

    public static void install() {
        var current = backend;
        if (current != null) current.install();
    }

    public static boolean ready() {
        var current = backend;
        return current != null && current.ready();
    }

    public static String backendId() {
        var current = backend;
        return current == null ? "none" : current.id();
    }

    public static Set<TouchCapability> capabilities() {
        var current = backend;
        return current == null
            ? Set.of()
            : current.capabilities();
    }

    public static boolean supports(
        TouchCapability capability
    ) {
        return capabilities().contains(capability);
    }

    public static TouchTracker tracker() {
        var current = backend;
        return current == null
            ? EMPTY
            : current.tracker();
    }

    public static boolean hasTouchActivity() {
        var current = backend;
        return current != null
            && current.hasTouchActivity();
    }

    public static boolean touchMousePressed() {
        var current = backend;
        return current != null
            && current.touchMousePressed();
    }
}
