package sulcraft.qmkraft.core.input;

public final class AnalogJoystick {

    public record State(
        float x,
        float y,
        float magnitude,
        boolean sprint
    ) {
        public static final State ZERO =
            new State(0, 0, 0, false);
    }

    private float deadzone = 0.10f;
    private float fullWalk = 0.85f;
    private float sprintEnter = 0.95f;
    private float sprintExit = 0.85f;
    private boolean autoSprint = true;
    private boolean sprinting;

    public State update(
        float dx,
        float dy,
        float radius
    ) {
        if (radius <= 0 ||
            !Float.isFinite(radius) ||
            !Float.isFinite(dx) ||
            !Float.isFinite(dy)) {
            return release();
        }

        float distance = (float) Math.hypot(dx, dy);

        if (distance == 0) return release();

        float raw = Math.min(1f, distance / radius);

        if (raw <= deadzone) return release();

        float magnitude = Math.clamp(
            (raw - deadzone) / (fullWalk - deadzone),
            0f, 1f
        );

        float x = dx / distance * magnitude;
        float y = dy / distance * magnitude;

        // Sprint only when moving sufficiently forward.
        boolean forward = -y >= magnitude * 0.7f;

        sprinting = autoSprint && forward &&
            raw >= (sprinting ? sprintExit : sprintEnter);

        return new State(x, y, magnitude, sprinting);
    }

    public State release() {
        sprinting = false;
        return State.ZERO;
    }
}
