package sulcraft.qmkraft.compat.bundlefix.api;

import java.util.Objects;

/**
 * Host-independent access to BundleFix services.
 */
public final class BundleFixRuntime {

    private static volatile BundleFixHost host;

    private BundleFixRuntime() {}

    public static synchronized void install(BundleFixHost provider) {
        Objects.requireNonNull(provider);

        if (host != null)
            throw new IllegalStateException(
                "BundleFix host already installed"
            );

        host = provider;
    }

    public static boolean isEnabled() {
        var current = host;
        return current != null && current.isEnabled();
    }

    public static boolean touchPressed() {
        var current = host;
        return current != null && current.touchPressed();
    }
}
