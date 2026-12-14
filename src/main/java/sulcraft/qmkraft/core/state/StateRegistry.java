package sulcraft.qmkraft.core.state;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;

public final class StateRegistry {
    private final HashMap<String, StateProvider> providers =
        new HashMap<>();

    private final HashSet<String> failed = new HashSet<>();

    public void register(String namespace, StateProvider provider) {
        Objects.requireNonNull(provider);

        if (providers.putIfAbsent(namespace, provider) != null) {
            throw new IllegalArgumentException(
                "Duplicate state provider: " + namespace
            );
        }
    }

    public FeatureState read(String id) {
        if (id == null) return FeatureState.UNAVAILABLE;

        int separator = id.indexOf(':');

        if (separator <= 0 || separator == id.length() - 1)
            return FeatureState.UNAVAILABLE;

        String namespace = id.substring(0, separator);
        var provider = providers.get(namespace);

        if (provider == null || failed.contains(namespace))
            return FeatureState.UNAVAILABLE;

        try {
            return Objects.requireNonNull(
                provider.read(id.substring(separator + 1))
            );
        } catch (RuntimeException | LinkageError error) {
            if (failed.add(namespace)) {
                sulcraft.qmkraft.core.diagnostics.Diagnostics.error(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.COMPATIBILITY, "[QMKraft] Disabled state provider: " + namespace, error);
            }

            return FeatureState.UNAVAILABLE;
        }
    }
}
