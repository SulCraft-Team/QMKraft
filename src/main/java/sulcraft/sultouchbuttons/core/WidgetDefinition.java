package sulcraft.sultouchbuttons.core;

public record WidgetDefinition(
    String id,
    String label,
    String action,
    float x,
    float y,
    float size
) {
    public boolean contains(float px, float py,
                            int width, int height) {
        float side = size * height;
        return px >= x * width
            && px < x * width + side
            && py >= y * height
            && py < y * height + side;
    }
}
