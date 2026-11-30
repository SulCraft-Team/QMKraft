package sulcraft.sultouchbuttons.core;

import java.util.*;

public final class WidgetRegistry {
    private final Map<String, WidgetDefinition> widgets =
        new LinkedHashMap<>();

    private final Map<FingerIdentity, String> claims =
        new HashMap<>();

    public void register(WidgetDefinition widget) {
        if (widgets.putIfAbsent(widget.id(), widget) != null) {
            throw new IllegalArgumentException(
                "Duplicate widget: " + widget.id()
            );
        }
    }

    public List<WidgetDefinition> widgets() {
        return List.copyOf(widgets.values());
    }

    public boolean claim(
        FingerIdentity finger,
        String widgetId
    ) {
        if (!widgets.containsKey(widgetId)
                || owns(finger)
                || isPressed(widgetId)) {
            return false;
        }

        claims.put(finger, widgetId);
        return true;
    }

    public boolean owns(FingerIdentity finger) {
        return claims.containsKey(finger);
    }

    public boolean isPressed(String widgetId) {
        return claims.containsValue(widgetId);
    }

    public void retainFingers(Set<FingerIdentity> down) {
        claims.keySet().retainAll(down);
    }

    public boolean hasClaims() {
        return !claims.isEmpty();
    }

    public void clearClaims() {
        claims.clear();
    }
}
