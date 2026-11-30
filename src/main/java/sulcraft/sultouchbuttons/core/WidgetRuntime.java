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

    private static
        sulcraft.sultouchbuttons.core.page.PageManager pages =
            new sulcraft.sultouchbuttons.core.page.PageManager(
                Map.of()
            );

    public static String currentPage() {
        return pages.current();
    }

    public static boolean canNavigate(String target) {
        return pages.canNavigate(target);
    }

    public static boolean navigate(String target) {
        var before = layers.activeLayers();

        if (!pages.navigate(target)) return false;

        layers.setPageLayers(pages.activeLayers());
        reconcileTransition(before);

        return true;
    }

    private static void reconcileTransition(Set<String> before) {
        var after = layers.activeLayers();

        registry.reconcile(layers.resolve());

        layers.transitionActions(before, after)
            .forEach(actions::execute);
    }

    private static Map<
        String, ProfileDefinition.NativeControl
    > nativeControls = Map.of();

    private static final
        sulcraft.sultouchbuttons.core.action.ActionRegistry actions =
            new sulcraft.sultouchbuttons.core.action.ActionRegistry();

    public static
        sulcraft.sultouchbuttons.core.action.ActionRegistry actions() {
        return actions;
    }

    private WidgetRuntime() {}

    public static WidgetRegistry registry() {
        return registry;
    }

    public static ProfileDefinition.NativeControl
        nativeControl(String id) {

        return nativeControls.get(id);
    }

    public static boolean isActive(WidgetDefinition widget) {
        if (widget.isPageAction()) {
            return pages.current().equals(widget.action());
        }

        if (widget.isLayerAction()) {
            return layers.isActive(widget.action());
        }

        if (widget.isProviderAction()) {
            return actions.isActive(widget.action());
        }

        return registry.isFunctionallyActive(widget.id());
    }

    public static void toggleLayer(String id) {
        var before = layers.activeLayers();

        layers.toggle(id);
        reconcileTransition(before);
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
            widget.action().type(),
            sulcraft.sultouchbuttons.core.appearance.WidgetStyle.from(
                widget.appearance()
            )
        );
    }

    private static java.util.List<String> lifecycleIds(
        java.util.List<ProfileDefinition.Action> hooks
    ) {
        if (hooks.size() > 64) {
            throw new IllegalArgumentException(
                "Too many lifecycle actions"
            );
        }

        return hooks.stream().map(action -> {
            if (!"provider".equals(action.type())
                    || !"tap".equals(action.mode())
                    || action.id() == null
                    || action.id().length() > 256
                    || !action.id().matches(
                        "[a-z0-9_.-]+:[a-z0-9/._-]+"
                    )) {
                throw new IllegalArgumentException(
                    "Invalid layer lifecycle action"
                );
            }

            return action.id();
        }).toList();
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
                    .toList(),
                lifecycleIds(layer.onEnter()),
                lifecycleIds(layer.onExit())
            ));
        }

        var nextPages =
            new sulcraft.sultouchbuttons.core.page.PageManager(
                layout.pages()
            );

        nextLayers.setPageLayers(nextPages.activeLayers());

        var next = new WidgetRegistry();
        next.reconcile(nextLayers.resolve());

        registry.clearClaims();

        layers.exitActions().forEach(actions::execute);

        registry = next;
        layers = nextLayers;
        pages = nextPages;
        nativeControls = layout.nativeControls();

        layers.transitionActions(
            Set.of(), layers.activeLayers()
        ).forEach(actions::execute);
    }
}
