package sulcraft.sultouchbuttons.core;

public record WidgetDefinition(
    String id,
    String label,
    String action,
    float x,
    float y,
    float size
) {
    public WidgetGeometry resolve(
        int screenWidth,
        int screenHeight
    ) {
        int side = Math.max(
            12, Math.round(size * screenHeight)
        );

        return new WidgetGeometry(
            Math.round(x * screenWidth),
            Math.round(y * screenHeight),
            side,
            side
        );
    }
}
