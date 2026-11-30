package sulcraft.sultouchbuttons.core;

import java.util.*;

public final class WidgetRegistry {
    private final Map<String, WidgetDefinition> widgets =
        new LinkedHashMap<>();

    private final Map<FingerIdentity, String> claims =
        new HashMap<>();

    private final Set<FingerIdentity> consumed =
        new HashSet<>();

    private final Set<String> toggled = new HashSet<>();
    private final Set<String> pendingHolds = new HashSet<>();

    private final Map<String, Long> pulses =
        new HashMap<>();

    public boolean isFunctionallyActive(String widgetId) {
        var widget = widgets.get(widgetId);

        if (widget == null || !widget.isBindingAction())
            return false;

        return switch (widget.mode()) {
            case "toggle" -> toggled.contains(widgetId);
            case "hold" -> isPressed(widgetId)
                || pendingHolds.contains(widgetId);
            default -> false;
        };
    }

    public void acknowledge(String widgetId) {
        var widget = widgets.get(widgetId);

        if (widget == null) return;

        int duration = widget.style().pulseDurationMs();

        if (duration > 0) {
            pulses.put(widgetId,
                System.nanoTime() + duration * 1_000_000L);
        }
    }

    public boolean isPulsing(String widgetId) {
        Long until = pulses.get(widgetId);

        if (until == null) return false;

        if (until - System.nanoTime() <= 0) {
            pulses.remove(widgetId);
            return false;
        }

        return true;
    }

    public boolean isActive(String widgetId) {
        return isPressed(widgetId)
            || toggled.contains(widgetId)
            || pendingHolds.contains(widgetId);
    }

    public boolean sampleBinding(String bindingId) {
        boolean active = false;

        for (var widget : widgets.values()) {
            if (!widget.isBindingAction()
                    || !widget.action().equals(bindingId))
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

    public void reconcile(List<WidgetDefinition> definitions) {
        var next = new LinkedHashMap<String, WidgetDefinition>();

        for (var widget : definitions) {
            if (next.putIfAbsent(widget.id(), widget) != null) {
                throw new IllegalArgumentException(
                    "Duplicate widget: " + widget.id()
                );
            }
        }

        var changed = new HashSet<String>();

        for (var entry : widgets.entrySet()) {
            if (!Objects.equals(
                    entry.getValue(),
                    next.get(entry.getKey()))) {
                changed.add(entry.getKey());
            }
        }

        claims.entrySet().removeIf(entry -> {
            if (!changed.contains(entry.getValue()))
                return false;

            consumed.add(entry.getKey());
            return true;
        });

        toggled.removeAll(changed);
        pendingHolds.removeAll(changed);
        pulses.keySet().removeAll(changed);

        widgets.clear();
        widgets.putAll(next);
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

        if (!widget.isBindingAction()) {
            return true;
        }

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
        return claims.containsKey(finger) || consumed.contains(finger);
    }

    public boolean isPressed(String widgetId) {
        return claims.containsValue(widgetId);
    }

    public void retainFingers(Set<FingerIdentity> down) {
        claims.keySet().retainAll(down);
        consumed.retainAll(down);
    }

    public boolean hasClaims() {
        return !claims.isEmpty() || !consumed.isEmpty();
    }

    public void clearClaims() {
        claims.clear();
        consumed.clear();
        toggled.clear();
        pendingHolds.clear();
        pulses.clear();
    }
}
