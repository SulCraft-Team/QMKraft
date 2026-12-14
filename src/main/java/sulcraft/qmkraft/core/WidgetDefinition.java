package sulcraft.qmkraft.core;

public record WidgetDefinition(
    String id,
    String label,
    String action,
    String mode,
    float x,
    float y,
    float width,
    float height,
    float opacity,
    String actionType,
    sulcraft.qmkraft.core.appearance.WidgetStyle style,
    String state,
    sulcraft.qmkraft.core.audio.WidgetSound sound,
    sulcraft.qmkraft.core.gesture.GestureSpec.Resolved gestures,
    String visibility
) {
    public WidgetDefinition(
        String id, String label, String action,
        String mode, float x, float y,
        float width, float height, float opacity,
        String actionType,
        sulcraft.qmkraft.core.appearance.WidgetStyle style,
        String state,
        sulcraft.qmkraft.core.audio.WidgetSound sound
    ) {
        this(id, label, action, mode, x, y, width, height,
             opacity, actionType, style, state, sound, null);
    }

    public WidgetDefinition(
        String id, String label, String action,
        String mode, float x, float y,
        float width, float height, float opacity,
        String actionType,
        sulcraft.qmkraft.core.appearance.WidgetStyle style,
        String state,
        sulcraft.qmkraft.core.audio.WidgetSound sound,
        sulcraft.qmkraft.core.gesture.GestureSpec.Resolved gestures
    ) {
        this(id, label, action, mode, x, y,
             width, height, opacity, actionType,
             style, state, sound, gestures, "auto");
    }

    public WidgetDefinition {
        if (visibility == null)
            visibility = "auto";
    }

    public boolean suppressPrimary() {
        return gestures != null && gestures.suppressPrimary();
    }
    public WidgetDefinition(
        String id, String label, String action,
        String mode, float x, float y,
        float width, float height, float opacity,
        String actionType,
        sulcraft.qmkraft.core.appearance.WidgetStyle style,
        String state
    ) {
        this(id, label, action, mode, x, y, width, height,
             opacity, actionType, style, state, null);
    }

    public WidgetDefinition(
        String id, String label, String action,
        String mode, float x, float y,
        float width, float height, float opacity,
        String actionType,
        sulcraft.qmkraft.core.appearance.WidgetStyle style
    ) {
        this(id, label, action, mode, x, y, width, height,
             opacity, actionType, style, null);
    }

    public WidgetDefinition(
        String id, String label, String action,
        String mode, float x, float y,
        float width, float height, float opacity,
        String actionType
    ) {
        this(id, label, action, mode, x, y,
             width, height, opacity, actionType,
             sulcraft.qmkraft.core.appearance.WidgetStyle.DEFAULT);
    }

    public WidgetDefinition(
        String id, String label, String action,
        String mode, float x, float y,
        float width, float height, float opacity
    ) {
        this(id, label, action, mode,
             x, y, width, height, opacity, "binding");
    }

    public boolean isProviderAction() {
        return "provider".equals(actionType);
    }

    public boolean isBindingAction() {
        return "binding".equals(actionType);
    }

    public boolean isPageAction() {
        return "page".equals(actionType);
    }

    public boolean isLayerAction() {
        return "layer".equals(actionType);
    }

    public WidgetDefinition(
        String id, String label, String action,
        String mode, float x, float y,
        float width, float height
    ) {
        this(id, label, action, mode,
             x, y, width, height, 1.0f);
    }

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
