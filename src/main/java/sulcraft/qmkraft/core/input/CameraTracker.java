package sulcraft.qmkraft.core.input;

import java.util.List;
import java.util.function.Predicate;

public final class CameraTracker {

    public record Turn(float x, float y) {
        public static final Turn ZERO = new Turn(0, 0);
    }

    private TouchTracker.Finger owner;

    private float lastX;
    private float lastY;

    public Turn update(
        List<TouchTracker.Finger> fingers,
        Predicate<TouchTracker.Finger> eligible
    ) {
        if (owner != null) {
            for (var finger : fingers) {
                if (!sameFinger(owner, finger))
                    continue;

                if (!eligible.test(finger)) {
                    clear();
                    return Turn.ZERO;
                }

                float dx = finger.x() - lastX;
                float dy = finger.y() - lastY;

                lastX = finger.x();
                lastY = finger.y();

                return new Turn(dx, dy);
            }

            clear();
            return Turn.ZERO;
        }

        for (var finger : fingers) {
            if (!eligible.test(finger))
                continue;

            owner = finger;

            lastX = finger.x();
            lastY = finger.y();

            // Initial contact never rotates the camera.
            return Turn.ZERO;
        }

        return Turn.ZERO;
    }

    private boolean sameFinger(
        TouchTracker.Finger a,
        TouchTracker.Finger b
    ) {
        return a.deviceId() == b.deviceId()
            && a.fingerId() == b.fingerId()
            && a.downNanos() == b.downNanos();
    }

    public boolean owns(
        TouchTracker.Finger finger
    ) {
        return owner != null &&
            sameFinger(owner, finger);
    }

    public boolean active() {
        return owner != null;
    }

    public void clear() {
        owner = null;
        lastX = 0;
        lastY = 0;
    }
}
