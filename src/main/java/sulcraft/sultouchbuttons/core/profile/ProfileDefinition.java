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
        List<Widget> widgets
    ) {}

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
        float height
    ) {}

    public record Action(
        String type,
        String id,
        String mode
    ) {}
}
