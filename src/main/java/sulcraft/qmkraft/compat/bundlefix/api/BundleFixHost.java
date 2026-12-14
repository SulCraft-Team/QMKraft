package sulcraft.qmkraft.compat.bundlefix.api;

/**
 * Services supplied by the application hosting BundleFix.
 * No Minecraft, SDL or QMKraft runtime dependencies.
 */
public interface BundleFixHost {
    boolean isEnabled();
    boolean touchPressed();
}
