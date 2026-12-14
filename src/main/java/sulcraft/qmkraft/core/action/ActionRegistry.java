package sulcraft.qmkraft.core.action;

import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

public final class ActionRegistry {
    private final Map<String, ActionProvider> providers =
        new HashMap<>();

    private final Set<String> failed = new HashSet<>();

    public void register(
        String namespace,
        ActionProvider provider
    ) {
        if (providers.putIfAbsent(namespace, provider) != null) {
            throw new IllegalArgumentException(
                "Duplicate provider: " + namespace
            );
        }
    }

    private record Resolved(
        String namespace,
        String action,
        ActionProvider provider
    ) {}

    private Resolved resolve(String id) {
        if (id == null) return null;

        int separator = id.indexOf(':');

        if (separator <= 0 || separator == id.length() - 1)
            return null;

        String namespace = id.substring(0, separator);
        String action = id.substring(separator + 1);

        if (failed.contains(namespace)) return null;

        var provider = providers.get(namespace);

        return provider == null
            ? null
            : new Resolved(namespace, action, provider);
    }

    private void fail(Resolved resolved, Throwable error) {
        if (failed.add(resolved.namespace())) {
            sulcraft.qmkraft.core.diagnostics.Diagnostics.error(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.COMPATIBILITY, "[QMKraft] Disabled provider: "
                + resolved.namespace(), error);
        }
    }

    public boolean isAvailable(String id) {
        var resolved = resolve(id);
        if (resolved == null) return false;

        try {
            return resolved.provider().supports(resolved.action())
                && resolved.provider().isAvailable(resolved.action());
        } catch (RuntimeException | LinkageError error) {
            fail(resolved, error);
            return false;
        }
    }

    public boolean isActive(String id) {
        if (!isAvailable(id)) return false;

        var resolved = resolve(id);
        if (resolved == null) return false;

        try {
            return resolved.provider().isActive(resolved.action());
        } catch (RuntimeException | LinkageError error) {
            fail(resolved, error);
            return false;
        }
    }

    public boolean execute(String id) {
        if (!isAvailable(id)) return false;

        var resolved = resolve(id);
        if (resolved == null) return false;

        try {
            resolved.provider().execute(resolved.action());
            return true;
        } catch (RuntimeException | LinkageError error) {
            fail(resolved, error);
            return false;
        }
    }
}
