package sulcraft.qmkraft.core.input;

/** Temporary HUD selection, independent of persisted preferences. */
public final class AutomaticHudMode {

    public enum Mode {
        FULL_TOUCH,
        STREAM_DECK,
        HIDDEN
    }

    public enum Activity {
        CONTROLLER,
        KEYBOARD_MOUSE,
        WORLD_TOUCH,
        WIDGET_TOUCH
    }

    public record Policy(
        boolean enabled,
        boolean controllerToDeck,
        boolean keyboardToDeck,
        boolean worldToFull,
        boolean consumeRestoreTouch
    ) {
        public static Policy defaults() {
            return new Policy(true, true, true, true, true);
        }
    }

    public record Transition(
        Mode before,
        Mode after,
        boolean consume
    ) {
        public boolean changed() {
            return before != after;
        }
    }

    private Mode automatic;

    public Mode resolve(
        Mode manual,
        boolean hidden,
        Policy policy
    ) {
        if (hidden || manual == Mode.HIDDEN)
            return Mode.HIDDEN;

        if (!policy.enabled() || automatic == null)
            return manual;

        return automatic;
    }

    public Transition activity(
        Activity activity,
        Mode manual,
        boolean hidden,
        Policy policy
    ) {
        Mode before = resolve(manual, hidden, policy);

        if (!policy.enabled() || before == Mode.HIDDEN)
            return new Transition(before, before, false);

        switch (activity) {
            case CONTROLLER -> {
                if (policy.controllerToDeck())
                    automatic = Mode.STREAM_DECK;
            }
            case KEYBOARD_MOUSE -> {
                if (policy.keyboardToDeck())
                    automatic = Mode.STREAM_DECK;
            }
            case WORLD_TOUCH -> {
                if (policy.worldToFull())
                    automatic = Mode.FULL_TOUCH;
            }
            case WIDGET_TOUCH -> {}
        }

        Mode after = resolve(manual, hidden, policy);

        boolean consume =
            activity == Activity.WORLD_TOUCH
            && before == Mode.STREAM_DECK
            && after == Mode.FULL_TOUCH
            && policy.consumeRestoreTouch();

        return new Transition(before, after, consume);
    }

    /** Called after explicit manual selection or policy changes. */
    public void reset() {
        automatic = null;
    }
}
