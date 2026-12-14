package sulcraft.qmkraft.core.gesture;

import java.util.*;
import sulcraft.qmkraft.core.FingerIdentity;

/** Native controls retain their original momentary output; this adds only locks. */
public final class NativeGestureRegistry {
    private static final class Control {
        final GestureSequence sequence;
        Set<FingerIdentity> fingers = Set.of();
        boolean locked;
        Control(GestureSpec.Resolved spec) { sequence = new GestureSequence(spec, true); }
    }
    private final Map<String, Control> controls = new LinkedHashMap<>();

    public NativeGestureRegistry(Map<String, GestureSpec.Resolved> specs) {
        specs.forEach((id, spec) -> {
            if (spec.suppressPrimary() || spec.patterns().stream().anyMatch(
                    p -> "trigger".equals(p.effect()))) {
                throw new IllegalArgumentException("Native gestures support hold/lock effects only: " + id);
            }
            controls.put(id, new Control(spec));
        });
    }
    public boolean supports(String id) { return controls.containsKey(id); }
    public boolean empty() { return controls.isEmpty(); }
    public boolean locked(String id) {
        var c = controls.get(id);
        return c != null && c.locked;
    }
    public boolean pressedOrLocked(String id) {
        var c = controls.get(id);
        return c != null && (c.locked || !c.fingers.isEmpty());
    }

    public void toggle(String id) {
        var c = controls.get(id);
        if (c == null) return;
        c.locked = !c.locked;
        c.sequence.reset();
    }
    private static void apply(Control c, GestureSpec.Pattern p) {
        if (p == null) return;
        switch (p.effect()) {
            case "lock" -> c.locked = true;
            case "unlock" -> c.locked = false;
            case "toggle_lock" -> c.locked = !c.locked;
            default -> throw new IllegalStateException("Unsupported native gesture effect");
        }
    }
    /** Called with actual native finger ownership, never with padded SDL button states. */
    public void update(Map<String, Set<FingerIdentity>> down, long now) {
        controls.forEach((id, c) -> {
            var next = down.getOrDefault(id, Set.of());
            boolean oldDown = !c.fingers.isEmpty();
            boolean newDown = !next.isEmpty();
            boolean replaced = oldDown && newDown && Collections.disjoint(c.fingers, next);
            if (oldDown && (!newDown || replaced)) apply(c, c.sequence.release(now));
            apply(c, c.sequence.advance(now));
            if (newDown && (!oldDown || replaced)) c.sequence.press(now, c.locked);
            c.fingers = Set.copyOf(next);
        });
    }
    public void clear() {
        controls.values().forEach(c -> {
            c.sequence.reset();
            c.fingers = Set.of();
            c.locked = false;
        });
    }
}
