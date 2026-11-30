package sulcraft.sultouchbuttons.core;

import java.util.*;

public final class WidgetRegistry {
    private final Map<String, WidgetDefinition> widgets =
        new LinkedHashMap<>();

    private final Map<FingerIdentity, String> claims =
        new HashMap<>();

    private final Set<String> toggled = new HashSet<>();
    private final Set<String> pendingHolds = new HashSet<>();

    public boolean isActive(String widgetId) {
        return isPressed(widgetId)
            || toggled.contains(widgetId)
            || pendingHolds.contains(widgetId);
    }

    public boolean sampleBinding(String bindingId) {
        boolean active = false;

        for (var widget : widgets.values()) {
            if (!widget.action().equals(bindingId))
                continue;

            if ("hold".equals(widget.mode())) {
                boolean pending = pendingHolds.remove(widget.id());
                active |= isPressed(widget.id()) || pending;
            }

            if ("toggle".equals(widget.mode())) {
                active |= toggled.contains(widget.id());
            }
        }

        return active;
    }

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

        var widget = widgets.get(widgetId);

        switch (widget.mode()) {
            case "hold" -> pendingHolds.add(widgetId);
            case "toggle" -> {
                if (!toggled.remove(widgetId)) {
                    toggled.add(widgetId);
                }
            }
        }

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
        toggled.clear();
        pendingHolds.clear();
    }
}
