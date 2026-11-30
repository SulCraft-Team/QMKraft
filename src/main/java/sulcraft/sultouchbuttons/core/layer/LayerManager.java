package sulcraft.sultouchbuttons.core.layer;

import java.util.*;
import sulcraft.sultouchbuttons.core.WidgetDefinition;

public final class LayerManager {

    public record Layer(
        String id,
        int priority,
        Set<String> hide,
        List<WidgetDefinition> widgets,
        List<String> onEnter,
        List<String> onExit
    ) {
        public Layer(String id, int priority,
                     Set<String> hide,
                     List<WidgetDefinition> widgets) {
            this(id, priority, hide, widgets,
                 List.of(), List.of());
        }

        public Layer {
            onEnter = List.copyOf(onEnter);
            onExit = List.copyOf(onExit);
            hide = Set.copyOf(hide);
            widgets = List.copyOf(widgets);
        }
    }

    private final List<WidgetDefinition> base;
    private final Map<String, Layer> layers =
        new LinkedHashMap<>();
    private final Set<String> active = new HashSet<>();

    public LayerManager(List<WidgetDefinition> base) {
        this.base = List.copyOf(base);
    }

    public void register(Layer layer) {
        if (layers.putIfAbsent(layer.id(), layer) != null) {
            throw new IllegalArgumentException(
                "Duplicate layer: " + layer.id()
            );
        }
    }

    public boolean isActive(String id) {
        return active.contains(id);
    }

    public void setActive(String id, boolean enabled) {
        if (!layers.containsKey(id)) {
            throw new IllegalArgumentException(
                "Unknown layer: " + id
            );
        }

        if (enabled) {
            active.add(id);
        } else {
            active.remove(id);
        }
    }

    public List<String> lifecycleActions(
        String id, boolean entering
    ) {
        var layer = layers.get(id);

        if (layer == null) {
            throw new IllegalArgumentException(
                "Unknown layer: " + id
            );
        }

        return entering
            ? layer.onEnter()
            : layer.onExit();
    }

    public List<String> exitActions() {
        return layers.values().stream()
            .filter(layer -> active.contains(layer.id()))
            .sorted(
                Comparator.comparingInt(Layer::priority)
                    .thenComparing(Layer::id)
                    .reversed()
            )
            .flatMap(layer -> layer.onExit().stream())
            .toList();
    }

    public void toggle(String id) {
        setActive(id, !isActive(id));
    }

    public Set<String> activeLayers() {
        return Set.copyOf(active);
    }

    public void reset() {
        active.clear();
    }

    public List<WidgetDefinition> resolve() {
        var result =
            new LinkedHashMap<String, WidgetDefinition>();

        for (var widget : base) {
            result.put(widget.id(), widget);
        }

        layers.values().stream()
            .filter(layer -> active.contains(layer.id()))
            .sorted(
                Comparator.comparingInt(Layer::priority)
                    .thenComparing(Layer::id)
            )
            .forEach(layer -> {
                layer.hide().forEach(result::remove);

                for (var widget : layer.widgets()) {
                    result.put(widget.id(), widget);
                }
            });

        return List.copyOf(result.values());
    }
}
