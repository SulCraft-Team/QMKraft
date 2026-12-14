package sulcraft.qmkraft.core.layer;

import java.util.*;
import sulcraft.qmkraft.core.WidgetDefinition;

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
    private final List<WidgetDefinition> globals;
    private final Map<String, Layer> layers =
        new LinkedHashMap<>();
    private final Set<String> active = new HashSet<>();
    private Set<String> pageActive = Set.of();

    public void setPageLayers(Set<String> ids) {
        if (!layers.keySet().containsAll(ids)) {
            throw new IllegalArgumentException(
                "Unknown page layer"
            );
        }

        pageActive = Set.copyOf(ids);
    }

    public boolean isManuallyActive(String id) {
        return active.contains(id);
    }

    public List<String> transitionActions(
        Set<String> before, Set<String> after
    ) {
        var order = Comparator.comparingInt(Layer::priority)
            .thenComparing(Layer::id);

        var result = new ArrayList<String>();

        layers.values().stream()
            .filter(l -> before.contains(l.id())
                && !after.contains(l.id()))
            .sorted(order.reversed())
            .forEach(l -> result.addAll(l.onExit()));

        layers.values().stream()
            .filter(l -> after.contains(l.id())
                && !before.contains(l.id()))
            .sorted(order)
            .forEach(l -> result.addAll(l.onEnter()));

        return List.copyOf(result);
    }

    public LayerManager(List<WidgetDefinition> base) {
        this(base, List.of());
    }

    public LayerManager(
        List<WidgetDefinition> base,
        List<WidgetDefinition> globals
    ) {
        this.base = List.copyOf(base);
        this.globals = List.copyOf(globals);
    }

    public void register(Layer layer) {
        if (layers.putIfAbsent(layer.id(), layer) != null) {
            throw new IllegalArgumentException(
                "Duplicate layer: " + layer.id()
            );
        }
    }

    public boolean isActive(String id) {
        return active.contains(id) || pageActive.contains(id);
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
            .filter(layer -> isActive(layer.id()))
            .sorted(
                Comparator.comparingInt(Layer::priority)
                    .thenComparing(Layer::id)
                    .reversed()
            )
            .flatMap(layer -> layer.onExit().stream())
            .toList();
    }

    public void toggle(String id) {
        setActive(id, !isManuallyActive(id));
    }

    public Set<String> activeLayers() {
        var effective = new HashSet<>(active);
        effective.addAll(pageActive);
        return Set.copyOf(effective);
    }

    public void reset() {
        active.clear();
        pageActive = Set.of();
    }

    public List<WidgetDefinition> resolve() {
        var result =
            new LinkedHashMap<String, WidgetDefinition>();

        for (var widget : base) {
            result.put(widget.id(), widget);
        }

        layers.values().stream()
            .filter(layer -> isActive(layer.id()))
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

        for (var widget : globals) {
            result.put(widget.id(), widget);
        }

        return List.copyOf(result.values());
    }
}
