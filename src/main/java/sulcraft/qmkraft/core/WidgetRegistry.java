package sulcraft.qmkraft.core;

import java.util.*;
import sulcraft.qmkraft.core.gesture.GestureSpec;
import sulcraft.qmkraft.core.gesture.GestureSequence;

public final class WidgetRegistry {
    private final Map<String, WidgetDefinition> widgets =
        new LinkedHashMap<>();

    private final Map<FingerIdentity, String> claims =
        new HashMap<>();

    private final Set<FingerIdentity> consumed =
        new HashSet<>();

    private final Set<String> toggled = new HashSet<>();
    private final Set<String> pendingHolds = new HashSet<>();

    private final Map<String, GestureSequence> sequences =
        new HashMap<>();

    private final Set<String> gestureLocks = new HashSet<>();

    public record GestureEvent(
        WidgetDefinition widget,
        GestureSpec.Target target
    ) {}

    private final List<GestureEvent> gestureEvents =
        new ArrayList<>();

    private void applyGesture(
        String id, GestureSpec.Pattern pattern
    ) {
        if (pattern == null) return;

        var widget = widgets.get(id);
        if (widget == null) return;

        switch (pattern.effect()) {
            case "lock" -> gestureLocks.add(id);
            case "unlock" -> {
                gestureLocks.remove(id);
                pendingHolds.remove(id);
            }
            case "toggle_lock" -> {
                if (!gestureLocks.remove(id)) {
                    gestureLocks.add(id);
                } else {
                    pendingHolds.remove(id);
                }
            }
            case "trigger" -> gestureEvents.add(
                new GestureEvent(widget, pattern.action())
            );
        }

        acknowledge(id);
    }

    public List<GestureEvent> drainGestureEvents() {
        var events = List.copyOf(gestureEvents);
        gestureEvents.clear();
        return events;
    }

    public boolean isCurrent(WidgetDefinition widget) {
        return Objects.equals(widgets.get(widget.id()), widget);
    }

    private final Map<String, Long> pulses =
        new HashMap<>();

    public boolean isFunctionallyActive(String widgetId) {
        var widget = widgets.get(widgetId);

        if (widget == null || !widget.isBindingAction()
                || widget.suppressPrimary())
            return false;

        return switch (widget.mode()) {
            case "toggle" -> toggled.contains(widgetId);
            case "hold" -> isPressed(widgetId)
                || pendingHolds.contains(widgetId)
                || gestureLocks.contains(widgetId);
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
            || gestureLocks.contains(widgetId)
            || pendingHolds.contains(widgetId);
    }

    public boolean sampleBinding(String bindingId) {
        boolean active = false;

        for (var widget : widgets.values()) {
            if (!widget.isBindingAction()
                    || widget.suppressPrimary()
                    || !widget.action().equals(bindingId))
                continue;

            if ("hold".equals(widget.mode())) {
                boolean pending = pendingHolds.remove(widget.id());
                active |= isPressed(widget.id()) || pending
                    || gestureLocks.contains(widget.id());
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

        sequences.keySet().removeAll(changed);
        gestureLocks.removeAll(changed);
        gestureEvents.removeIf(
            event -> changed.contains(event.widget().id())
        );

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

        if (widget.gestures() != null) {
            long now = System.nanoTime();

            var sequence = sequences.computeIfAbsent(
                widgetId,
                id -> new GestureSequence(widget.gestures())
            );

            applyGesture(widgetId, sequence.advance(now));
            sequence.press(now, gestureLocks.contains(widgetId));
        }

        if (!widget.isBindingAction() || widget.suppressPrimary()) {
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
        long now = System.nanoTime();

        for (var claim : claims.entrySet()) {
            if (!down.contains(claim.getKey())) {
                String id = claim.getValue();
                var sequence = sequences.get(id);

                if (sequence != null) {
                    applyGesture(id, sequence.release(now));
                }
            }
        }

        claims.keySet().retainAll(down);

        for (var entry : sequences.entrySet()) {
            applyGesture(
                entry.getKey(), entry.getValue().advance(now)
            );
        }
        consumed.retainAll(down);
    }

    public boolean hasClaims() {
        return !claims.isEmpty() || !consumed.isEmpty();
    }

    public void quarantine(Set<FingerIdentity> contacts) {
        clearClaims();
        consumed.addAll(contacts);
    }

    public void clearClaims() {
        claims.clear();
        consumed.clear();
        sequences.clear();
        gestureLocks.clear();
        gestureEvents.clear();

        toggled.clear();
        pendingHolds.clear();
        pulses.clear();
    }
}
