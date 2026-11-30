package sulcraft.sultouchbuttons.core;

public record WidgetGeometry(
    int x,
    int y,
    int width,
    int height
) {
    public boolean contains(float px, float py) {
        return px >= x
            && px < x + width
            && py >= y
            && py < y + height;
    }

    public int centerX() {
        return x + width / 2;
    }

    public int centerY() {
        return y + height / 2;
    }
}
