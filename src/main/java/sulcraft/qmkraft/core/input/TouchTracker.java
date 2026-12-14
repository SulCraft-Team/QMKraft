package sulcraft.qmkraft.core.input;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import sulcraft.qmkraft.core.FingerIdentity;

public final class TouchTracker {

    public record Finger(
        long deviceId,
        long fingerId,
        float x,
        float y,
        float startX,
        float startY,
        float pressure,
        long downNanos
    ) {}

    private final Map<FingerIdentity, Finger> fingers =
        new LinkedHashMap<>();

    public enum EventType {
        DOWN, MOVE, UP, CANCEL, RESET
    }

    public record Event(
        EventType type,
        Finger finger,
        long nanos
    ) {}

    private final ArrayDeque<Event> events =
        new ArrayDeque<>();

    private void publish(Event event) {
        if (events.size() >= 2048) {
            events.clear();

            events.add(new Event(
                EventType.RESET,
                null,
                System.nanoTime()
            ));

            return;
        }

        events.add(event);
    }

    public synchronized List<Finger> discardScreenEvents() {
        events.clear();
        return List.copyOf(fingers.values());
    }

    public synchronized List<Event> drainEvents() {
        var result = List.copyOf(events);
        events.clear();
        return result;
    }

    public synchronized void down(
        long device, long id,
        float x, float y, float pressure
    ) {
        long now = System.nanoTime();

        var finger = new Finger(
            device, id, x, y, x, y,
            pressure, now
        );

        fingers.put(
            new FingerIdentity(device, id),
            finger
        );

        publish(new Event(
            EventType.DOWN, finger, now
        ));
    }

    public synchronized void move(
        long device, long id,
        float x, float y, float pressure
    ) {
        var key = new FingerIdentity(device, id);
        var old = fingers.get(key);

        if (old == null) return;

        var finger = new Finger(
            device, id, x, y,
            old.startX(), old.startY(),
            pressure, old.downNanos()
        );

        fingers.put(key, finger);

        publish(new Event(
            EventType.MOVE,
            finger,
            System.nanoTime()
        ));
    }

    public synchronized void up(long device, long id) {
        finish(device, id, EventType.UP);
    }

    public synchronized void up(
        long device, long id,
        float x, float y, float pressure
    ) {
        move(device, id, x, y, pressure);
        finish(device, id, EventType.UP);
    }

    public synchronized void cancel(
        long device, long id
    ) {
        finish(device, id, EventType.CANCEL);
    }

    private void finish(
        long device, long id, EventType type
    ) {
        var finger = fingers.remove(
            new FingerIdentity(device, id)
        );

        if (finger != null) {
            publish(new Event(
                type, finger, System.nanoTime()
            ));
        }
    }

    public synchronized List<Finger> snapshot() {
        return List.copyOf(fingers.values());
    }

    public synchronized void clear() {
        fingers.clear();
        events.clear();

        publish(new Event(
            EventType.RESET,
            null,
            System.nanoTime()
        ));
    }
}
