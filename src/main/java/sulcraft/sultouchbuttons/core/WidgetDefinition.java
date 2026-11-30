package sulcraft.sultouchbuttons.core;

public record WidgetDefinition(
    String id,
    String label,
    String action,
    String mode,
    float x,
    float y,
    float width,
    float height
) {
    public WidgetGeometry resolve(
        int screenWidth,
        int screenHeight
    ) {
        return new WidgetGeometry(
            Math.round(x * screenWidth),
            Math.round(y * screenHeight),
            Math.max(12, Math.round(width * screenHeight)),
            Math.max(12, Math.round(height * screenHeight))
        );
    }
}
