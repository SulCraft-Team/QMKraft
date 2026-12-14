package sulcraft.qmkraft.core.input;

import java.util.function.Consumer;
import java.util.function.Predicate;

public final class WorldGestureTracker {

    public enum Phase {
        IDLE,
        PENDING,
        LOOK,
        HOLD
    }

    public enum Transition {
        LAND,
        TAP,
        LOOK,
        HOLD,
        RELEASE,
        CANCEL
    }

    public record Decision(
        Transition transition,
        TouchTracker.Finger finger
    ) {}

    private final Consumer<Decision> output;
    private final long holdNanos;
    private final float slop;

    private TouchTracker.Finger owner;
    private Phase phase = Phase.IDLE;

    public WorldGestureTracker(
        long holdNanos,
        float slop,
        Consumer<Decision> output
    ) {
        this.holdNanos = holdNanos;
        this.slop = slop;
        this.output = output;
    }

    public Phase phase() {
        return phase;
    }

    public boolean owns(TouchTracker.Finger finger) {
        return owner != null
            && finger != null
            && owner.deviceId() == finger.deviceId()
            && owner.fingerId() == finger.fingerId()
            && owner.downNanos() == finger.downNanos();
    }

    private void emit(Transition transition) {
        output.accept(new Decision(
            transition, owner
        ));
    }

    private void reset() {
        owner = null;
        phase = Phase.IDLE;
    }

    public void cancel() {
        if (owner != null)
            emit(Transition.CANCEL);

        reset();
    }

    public void accept(
        TouchTracker.Event event,
        float aspect,
        Predicate<TouchTracker.Finger> reserved
    ) {
        var finger = event.finger();

        switch (event.type()) {
            case RESET -> cancel();

            case DOWN -> {
                if (owner != null || reserved.test(finger))
                    return;

                owner = finger;
                phase = Phase.PENDING;

                emit(Transition.LAND);
            }

            case MOVE -> {
                if (!owns(finger))
                    return;

                owner = finger;

                advance(event.nanos(), aspect);
            }

            case UP -> {
                if (!owns(finger))
                    return;

                owner = finger;

                advance(event.nanos(), aspect);

                emit(phase == Phase.PENDING
                    ? Transition.TAP
                    : Transition.RELEASE);

                reset();
            }

            case CANCEL -> {
                if (owns(finger))
                    cancel();
            }
        }
    }

    public void advance(long now, float aspect) {
        if (phase != Phase.PENDING || owner == null)
            return;

        float dx =
            (owner.x() - owner.startX()) * aspect;

        float dy =
            owner.y() - owner.startY();

        if (dx * dx + dy * dy > slop * slop) {
            phase = Phase.LOOK;
            emit(Transition.LOOK);
        } else if (now - owner.downNanos() >= holdNanos) {
            phase = Phase.HOLD;
            emit(Transition.HOLD);
        }
    }
}
