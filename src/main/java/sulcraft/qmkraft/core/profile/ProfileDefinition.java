package sulcraft.qmkraft.core.profile;

import java.util.List;
import java.util.Map;

public record ProfileDefinition(
    int schemaVersion,
    String id,
    String name,
    Map<String, Layout> layouts,
    Map<String, sulcraft.qmkraft.core.audio.WidgetSound> actionSounds
) {
    public ProfileDefinition(
        int schemaVersion, String id, String name,
        Map<String, Layout> layouts
    ) {
        this(schemaVersion, id, name, layouts, Map.of());
    }

    public ProfileDefinition {
        actionSounds = actionSounds == null
            ? Map.of() : Map.copyOf(actionSounds);

        if (actionSounds.size() > 512)
            throw new IllegalArgumentException(
                "Too many action sounds"
            );

        for (String action : actionSounds.keySet()) {
            if (action.length() > 256 ||
                !action.matches("[a-z0-9_.-]+:[a-z0-9/._-]+"))
                throw new IllegalArgumentException(
                    "Invalid sound action: " + action
                );
        }
    }

    public record Layout(
        List<Widget> widgets,
        Map<String, NativeControl> nativeControls,
        Map<String, Layer> layers,
        Map<String, List<String>> pages
    ) {
        public Layout(
            List<Widget> widgets,
            Map<String, NativeControl> nativeControls,
            Map<String, Layer> layers
        ) {
            this(widgets, nativeControls, layers, Map.of());
        }

        public Layout {
            if (pages == null) {
                pages = Map.of();
            } else {
                var copy =
                    new java.util.LinkedHashMap<String, List<String>>();

                pages.forEach((id, ids) ->
                    copy.put(id, List.copyOf(ids))
                );

                pages = Map.copyOf(copy);
            }

            nativeControls = nativeControls == null
                ? Map.of()
                : Map.copyOf(nativeControls);

            layers = layers == null
                ? Map.of()
                : Map.copyOf(layers);
        }

        public Layout(List<Widget> widgets) {
            this(widgets, Map.of(), Map.of());
        }

        public Layout(
            List<Widget> widgets,
            Map<String, NativeControl> nativeControls
        ) {
            this(widgets, nativeControls, Map.of());
        }
    }

    public record Layer(
        int priority,
        List<String> hide,
        List<Widget> widgets,
        List<Action> onEnter,
        List<Action> onExit
    ) {
        public Layer(int priority, List<String> hide,
                     List<Widget> widgets) {
            this(priority, hide, widgets, List.of(), List.of());
        }

        public Layer {
            onEnter = onEnter == null
                ? List.of() : List.copyOf(onEnter);

            onExit = onExit == null
                ? List.of() : List.copyOf(onExit);

            hide = hide == null
                ? List.of()
                : List.copyOf(hide);

            widgets = widgets == null
                ? List.of()
                : List.copyOf(widgets);
        }
    }

    public record NativeControl(
        Float x,
        Float y,
        Float size,
        Boolean visible
    ) {
        public boolean isVisible() {
            return visible == null || visible;
        }
    }

    public record Widget(
        String id,
        String type,
        Position position,
        Appearance appearance,
        Action action,
        String state,
        sulcraft.qmkraft.core.audio.WidgetSound sound
    ) {
        public Widget(
            String id, String type, Position position,
            Appearance appearance, Action action, String state
        ) {
            this(id, type, position, appearance, action, state, null);
        }

        public Widget(
            String id, String type, Position position,
            Appearance appearance, Action action
        ) {
            this(id, type, position, appearance, action, null);
        }

        public Widget {
            if (state != null &&
                    (state.length() > 256 ||
                     !state.matches("[a-z0-9_.-]+:[a-z0-9/._-]+"))) {
                throw new IllegalArgumentException(
                    "Invalid widget state reference: " + state
                );
            }
        }
    }

    public record Position(
        String anchor,
        float x,
        float y
    ) {}

    public record Appearance(
        String label,
        String shape,
        float width,
        float height,
        Float opacity,
        AppearanceOverride active,
        AppearanceOverride pressed,
        PulseAppearance pulse,
        AppearanceOverride unavailable
    ) {
        public Appearance(
            String label, String shape,
            float width, float height, Float opacity
        ) {
            this(label, shape, width, height, opacity,
                 null, null, null, null);
        }

        public Appearance(
            String label, String shape,
            float width, float height
        ) {
            this(label, shape, width, height, null);
        }

        public float effectiveOpacity() {
            return opacity == null ? 1.0f : opacity;
        }
    }

    public record AppearanceOverride(
        String label,
        Float opacity
    ) {}

    public record PulseAppearance(
        int durationMs,
        String label,
        Float opacity
    ) {}

    public record Action(
        String type,
        String id,
        String mode
    ) {}
}
