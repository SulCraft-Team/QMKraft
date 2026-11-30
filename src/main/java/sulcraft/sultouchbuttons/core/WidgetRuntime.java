package sulcraft.sultouchbuttons.core;

import java.util.Map;
import java.util.Set;

import sulcraft.sultouchbuttons.core.layer.LayerManager;
import sulcraft.sultouchbuttons.core.profile.ProfileDefinition;
import sulcraft.sultouchbuttons.core.profile.ProfileValidator;

public final class WidgetRuntime {

    private static WidgetRegistry registry =
        new WidgetRegistry();

    private static LayerManager layers =
        new LayerManager(java.util.List.of());

    private static Map<
        String, ProfileDefinition.NativeControl
    > nativeControls = Map.of();

    private WidgetRuntime() {}

    public static WidgetRegistry registry() {
        return registry;
    }

    public static ProfileDefinition.NativeControl
        nativeControl(String id) {

        return nativeControls.get(id);
    }

    public static boolean isActive(WidgetDefinition widget) {
        if (widget.isLayerAction()) {
            return layers.isActive(widget.action());
        }

        return registry.isActive(widget.id());
    }

    public static void toggleLayer(String id) {
        layers.toggle(id);
        registry.reconcile(layers.resolve());
    }

    public static Set<String> activeLayers() {
        return layers.activeLayers();
    }

    private static WidgetDefinition convert(
        ProfileDefinition.Widget widget
    ) {
        return new WidgetDefinition(
            widget.id(),
            widget.appearance().label(),
            widget.action().id(),
            widget.action().mode(),
            widget.position().x(),
            widget.position().y(),
            widget.appearance().width(),
            widget.appearance().height(),
            widget.appearance().effectiveOpacity(),
            widget.action().type()
        );
    }

    public static void activate(
        ProfileDefinition profile,
        String layoutId
    ) {
        ProfileValidator.validate(profile);

        var layout = profile.layouts().get(layoutId);

        if (layout == null) {
            throw new IllegalArgumentException(
                "Unknown layout: " + layoutId
            );
        }

        var nextLayers = new LayerManager(
            layout.widgets().stream()
                .map(WidgetRuntime::convert)
                .toList()
        );

        for (var entry : layout.layers().entrySet()) {
            var layer = entry.getValue();

            nextLayers.register(new LayerManager.Layer(
                entry.getKey(),
                layer.priority(),
                Set.copyOf(layer.hide()),
                layer.widgets().stream()
                    .map(WidgetRuntime::convert)
                    .toList()
            ));
        }

        var next = new WidgetRegistry();
        next.reconcile(nextLayers.resolve());

        registry.clearClaims();

        registry = next;
        layers = nextLayers;
        nativeControls = layout.nativeControls();
    }
}
