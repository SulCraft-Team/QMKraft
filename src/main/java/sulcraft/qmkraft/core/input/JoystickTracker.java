package sulcraft.qmkraft.core.input;

import java.util.List;

public final class JoystickTracker {

    private final AnalogJoystick joystick =
        new AnalogJoystick();

    private TouchTracker.Finger owner;

    private float anchorX;
    private float anchorY;

    private AnalogJoystick.State state =
        AnalogJoystick.State.ZERO;

    public AnalogJoystick.State update(
        List<TouchTracker.Finger> fingers,
        int width,
        int height
    ) {
        if (width <= 0 || height <= 0) {
            return clear();
        }

        float radius = height * 0.11f;

        // Height-relative bottom-left resting position.
        float restX = height * 0.17f;
        float restY = height * 0.83f;

        if (owner != null) {
            for (var finger : fingers) {
                if (sameFinger(owner, finger)) {
                    state = joystick.update(
                        finger.x() * width - anchorX,
                        finger.y() * height - anchorY,
                        radius
                    );

                    return state;
                }
            }

            return clear();
        }

        for (var finger : fingers) {
            float px = finger.startX() * width;
            float py = finger.startY() * height;

            if (Math.hypot(
                    px - restX,
                    py - restY
                ) > radius) continue;

            owner = finger;

            // Floating joystick: anchor at initial contact.
            anchorX = px;
            anchorY = py;

            state = joystick.update(
                finger.x() * width - anchorX,
                finger.y() * height - anchorY,
                radius
            );

            return state;
        }

        return AnalogJoystick.State.ZERO;
    }

    private boolean sameFinger(
        TouchTracker.Finger a,
        TouchTracker.Finger b
    ) {
        return a.deviceId() == b.deviceId()
            && a.fingerId() == b.fingerId()
            && a.downNanos() == b.downNanos();
    }

    public AnalogJoystick.State state() {
        return state;
    }

    public boolean owns(TouchTracker.Finger finger) {
        return owner != null && sameFinger(owner, finger);
    }

    public boolean ownsFinger() {
        return owner != null;
    }

    public record VisualPosition(float x, float y) {}

    public VisualPosition visualPosition(
        List<TouchTracker.Finger> fingers,
        int width,
        int height
    ) {
        if (owner == null || width <= 0 || height <= 0)
            return new VisualPosition(0, 0);

        float radius = height * 0.11f;

        for (var finger : fingers) {
            if (!sameFinger(owner, finger)) continue;

            float dx = (finger.x() * width - anchorX) / radius;
            float dy = (finger.y() * height - anchorY) / radius;

            float length = (float) Math.hypot(dx, dy);

            if (length > 1f) {
                dx /= length;
                dy /= length;
            }

            return new VisualPosition(dx, dy);
        }

        return new VisualPosition(0, 0);
    }

    public float anchorX() {
        return anchorX;
    }

    public float anchorY() {
        return anchorY;
    }

    public AnalogJoystick.State clear() {
        owner = null;
        state = joystick.release();
        return state;
    }
}
