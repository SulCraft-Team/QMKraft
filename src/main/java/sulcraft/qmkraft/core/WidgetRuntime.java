package sulcraft.qmkraft.core;

import java.util.Map;
import java.util.Set;

import sulcraft.qmkraft.core.layer.LayerManager;
import sulcraft.qmkraft.core.profile.ProfileDefinition;
import sulcraft.qmkraft.core.profile.ProfileValidator;

public final class WidgetRuntime {

    private static WidgetRegistry registry =
        new WidgetRegistry();

    private static LayerManager layers =
        new LayerManager(java.util.List.of());

    private static
        sulcraft.qmkraft.core.page.PageManager pages =
            new sulcraft.qmkraft.core.page.PageManager(
                Map.of()
            );

    private static final
        sulcraft.qmkraft.core.collection.CollectionRegistry collections =
            new sulcraft.qmkraft.core.collection.CollectionRegistry();

    public static sulcraft.qmkraft.core.collection.CollectionRegistry
        collections() {
        return collections;
    }

    public static void refreshCollections() {
        registry.reconcile(
            collections.resolve(pages.current(), layers.resolve())
        );
    }

    public static String currentPage() {
        return pages.current();
    }

    public static boolean canNavigate(String target) {
        return collections.handlesNavigation(
            pages.current(), target
        ) || pages.canNavigate(target);
    }

    public static boolean navigate(String target) {

        if (collections.navigate(pages.current(), target))
            return true;

        var before = layers.activeLayers();

        if (!pages.navigate(target)) return false;

        layers.setPageLayers(pages.activeLayers());
        collections.enter(pages.current());
        reconcileTransition(before);

        return true;
    }

    private static void reconcileTransition(Set<String> before) {
        var after = layers.activeLayers();

        refreshCollections();

        layers.transitionActions(before, after)
            .forEach(actions::execute);
    }

    private static Map<
        String, ProfileDefinition.NativeControl
    > nativeControls = Map.of();

    private static sulcraft.qmkraft.core.gesture.NativeGestureRegistry nativeGestures =
        new sulcraft.qmkraft.core.gesture.NativeGestureRegistry(Map.of());

    public static sulcraft.qmkraft.core.gesture.NativeGestureRegistry nativeGestures() {
        return nativeGestures;
    }

    private static final
        sulcraft.qmkraft.core.action.ActionRegistry actions =
            new sulcraft.qmkraft.core.action.ActionRegistry();

    private static final
        sulcraft.qmkraft.core.appearance.OpacityOverride opacity =
            new sulcraft.qmkraft.core.appearance.OpacityOverride();

    static {
        actions.register("qmkraft", opacity);
        actions.register("qmkraft_settings",
            new sulcraft.qmkraft.core.settings.SettingsActions());
        actions.register("qmkraft_native",
            new sulcraft.qmkraft.core.gesture.NativeGestureActions(WidgetRuntime::nativeGestures));
    }

    public static boolean opacityOverride() {
        return opacity.enabled();
    }

    public static
        sulcraft.qmkraft.core.action.ActionRegistry actions() {
        return actions;
    }

    private static final
        sulcraft.qmkraft.core.state.StateRegistry states =
            new sulcraft.qmkraft.core.state.StateRegistry();

    public static sulcraft.qmkraft.core.state.StateRegistry states() {
        return states;
    }

    private static Map<
        String, sulcraft.qmkraft.core.audio.WidgetSound
    > actionSounds = Map.of();

    public static sulcraft.qmkraft.core.audio.WidgetSound
        soundFor(WidgetDefinition widget) {

        return widget.sound() != null
            ? widget.sound()
            : actionSounds.get(widget.action());
    }

    private static final
        sulcraft.qmkraft.core.input.HudVisibility hud =
            new sulcraft.qmkraft.core.input.HudVisibility();

    public static sulcraft.qmkraft.core.input.HudVisibility
        hudVisibility() {
        return hud;
    }

    public static boolean isVisible(WidgetDefinition widget) {
        var policy = sulcraft.qmkraft.core.input.HudVisibility
            .Policy.valueOf(
                widget.visibility().toUpperCase(java.util.Locale.ROOT)
            );

        return hud.visible(
            policy, null, null,
            registry.isPressed(widget.id())
        );
    }

    private static String resolveVisibility(
        String widget, String layer, String pack
    ) {
        for (String value : new String[] {
                widget, layer, pack
        }) {
            if (value != null && !"inherit".equals(value))
                return value;
        }

        return "auto";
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
        ProfileDefinition.Widget widget,
        sulcraft.qmkraft.core.gesture.GestureTiming defaults,
        String layerVisibility,
        String packVisibility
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
            sulcraft.qmkraft.core.appearance.WidgetStyle.from(
                widget.appearance()
            ),
            widget.state(),
            widget.sound(),
            widget.gestures() == null ? null
                : widget.gestures().resolve(defaults),
            resolveVisibility(
                widget.visibility(),
                layerVisibility,
                packVisibility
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

    public static final class PreparedActivation {
        private final Map<
            String, sulcraft.qmkraft.core.audio.WidgetSound
        > actionSounds;

        private final WidgetRegistry registry;
        private final LayerManager layers;
        private final sulcraft.qmkraft.core.page.PageManager pages;
        private final Map<String, ProfileDefinition.NativeControl>
            nativeControls;
        private final sulcraft.qmkraft.core.gesture.NativeGestureRegistry nativeGestures;

        private PreparedActivation(
            WidgetRegistry registry,
            LayerManager layers,
            sulcraft.qmkraft.core.page.PageManager pages,
            Map<String, ProfileDefinition.NativeControl> nativeControls,
            Map<String, sulcraft.qmkraft.core.audio.WidgetSound> actionSounds,
            sulcraft.qmkraft.core.gesture.NativeGestureRegistry nativeGestures
        ) {
            this.actionSounds = actionSounds;
            this.registry = registry;
            this.layers = layers;
            this.pages = pages;
            this.nativeControls = nativeControls;
            this.nativeGestures = nativeGestures;
        }
    }

    public static PreparedActivation prepare(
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
                .map(w -> convert(w, profile.gestureDefaults(), null, profile.defaultVisibility()))
                .toList(),
            layout.globalWidgets().stream()
                .map(w -> convert(w, profile.gestureDefaults(), null, profile.defaultVisibility()))
                .toList()
        );

        for (var entry : layout.layers().entrySet()) {
            var layer = entry.getValue();

            nextLayers.register(new LayerManager.Layer(
                entry.getKey(),
                layer.priority(),
                Set.copyOf(layer.hide()),
                layer.widgets().stream()
                    .map(w -> convert(w, profile.gestureDefaults(), layer.visibility(), profile.defaultVisibility()))
                    .toList(),
                lifecycleIds(layer.onEnter()),
                lifecycleIds(layer.onExit())
            ));
        }

        var nextPages =
            new sulcraft.qmkraft.core.page.PageManager(
                layout.pages()
            );

        nextLayers.setPageLayers(nextPages.activeLayers());

        var next = new WidgetRegistry();
        next.reconcile(nextLayers.resolve());

        var nativeSpecs = new java.util.LinkedHashMap<String,
            sulcraft.qmkraft.core.gesture.GestureSpec.Resolved>();
        layout.nativeControls().forEach((id, control) -> {
            if (control.gestures() != null) {
                if (!control.isVisible()) throw new IllegalArgumentException(
                    "Gestures on hidden native control: " + id);
                nativeSpecs.put(id, control.gestures().resolve(profile.gestureDefaults()));
            }
        });
        var nextNative = new sulcraft.qmkraft.core.gesture.NativeGestureRegistry(nativeSpecs);

        return new PreparedActivation(
            next,
            nextLayers,
            nextPages,
            layout.nativeControls(),
            profile.actionSounds(),
            nextNative
        );
    }

    public static void commit(PreparedActivation prepared) {
        java.util.Objects.requireNonNull(prepared);

        registry.clearClaims();
        nativeGestures.clear();

        layers.exitActions().forEach(actions::execute);

        opacity.reset();

        registry = prepared.registry;
        layers = prepared.layers;
        pages = prepared.pages;
        nativeControls = prepared.nativeControls;
        nativeGestures = prepared.nativeGestures;
        actionSounds = prepared.actionSounds;

        layers.transitionActions(
            Set.of(), layers.activeLayers()
        ).forEach(actions::execute);
    }

    public static void activate(
        ProfileDefinition profile,
        String layoutId
    ) {
        commit(prepare(profile, layoutId));
    }

}
