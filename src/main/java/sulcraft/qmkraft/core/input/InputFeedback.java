package sulcraft.qmkraft.core.input;

import java.util.HashMap;
import java.util.Map;

public final class InputFeedback<K> {

    private final Map<K, Long> presses = new HashMap<>();
    private final long duration;

    public InputFeedback(long durationNanos) {
        this.duration = Math.max(0, durationNanos);
    }

    public void press(K key, long now) {
        presses.entrySet().removeIf(
            e -> now - e.getValue() >= duration
        );

        presses.put(key, now);
    }

    public boolean active(K key, long now) {
        Long time = presses.get(key);

        return time != null
            && now - time >= 0
            && now - time < duration;
    }

    public void clear() {
        presses.clear();
    }
}
