package sulcraft.qmkraft.core.collection;

import java.util.*;
import sulcraft.qmkraft.core.WidgetDefinition;

public final class CollectionRegistry {
    private final Map<String, CollectionProvider> providers =
        new HashMap<>();

    public void register(String id, CollectionProvider provider) {
        if (providers.putIfAbsent(id, provider) != null)
            throw new IllegalArgumentException(
                "Duplicate collection: " + id
            );
    }

    public boolean handlesNavigation(
        String id, String target
    ) {
        var provider = providers.get(id);

        return provider != null
            && provider.handlesNavigation(target);
    }

    public boolean navigate(String id, String target) {
        var provider = providers.get(id);

        if (provider == null
                || !provider.handlesNavigation(target))
            return false;

        provider.navigate(target);
        return true;
    }

    public void enter(String id) {
        var provider = providers.get(id);
        if (provider != null) provider.reset();
    }

    public List<WidgetDefinition> resolve(
        String id, List<WidgetDefinition> base
    ) {
        var provider = providers.get(id);
        if (provider == null) return base;

        var result = new LinkedHashMap<String, WidgetDefinition>();

        for (var widget : base)
            result.put(widget.id(), widget);

        try {
            for (var widget : provider.widgets())
                result.putIfAbsent(widget.id(), widget);
        } catch (RuntimeException | LinkageError error) {
            sulcraft.qmkraft.core.diagnostics.Diagnostics.error(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.COMPATIBILITY, "[QMKraft] Collection unavailable: " + id, error);
        }

        return List.copyOf(result.values());
    }
}
