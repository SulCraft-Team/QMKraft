package sulcraft.sultouchbuttons.core.profile;

import java.util.List;
import java.util.Map;

public record ProfileDefinition(
    int schemaVersion,
    String id,
    String name,
    Map<String, Layout> layouts
) {
    public record Layout(
        List<Widget> widgets,
        Map<String, NativeControl> nativeControls
    ) {
        public Layout {
            nativeControls = nativeControls == null
                ? Map.of()
                : Map.copyOf(nativeControls);
        }

        public Layout(List<Widget> widgets) {
            this(widgets, Map.of());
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
        Action action
    ) {}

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
        Float opacity
    ) {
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

    public record Action(
        String type,
        String id,
        String mode
    ) {}
}
