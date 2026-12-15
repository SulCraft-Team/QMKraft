package sulcraft.qmkraft.core.input;

import static sulcraft.qmkraft.core.input.AutomaticHudMode.Mode.*;
import static sulcraft.qmkraft.core.input.AutomaticHudMode.Activity.*;

public final class AutomaticHudModeSmokeTest {

    private static void check(boolean value, String name) {
        if (!value)
            throw new AssertionError(name);

        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) {
        var state = new AutomaticHudMode();
        var policy = AutomaticHudMode.Policy.defaults();

        check(
            state.resolve(FULL_TOUCH, false, policy) == FULL_TOUCH,
            "Initial manual mode"
        );

        check(
            state.activity(CONTROLLER, FULL_TOUCH, false, policy)
                .after() == STREAM_DECK,
            "Controller selects Deck"
        );

        check(
            !state.activity(WIDGET_TOUCH, FULL_TOUCH, false, policy)
                .changed(),
            "Widget touch preserves Deck"
        );

        var restore =
            state.activity(WORLD_TOUCH, FULL_TOUCH, false, policy);

        check(
            restore.after() == FULL_TOUCH && restore.consume(),
            "World touch restores gameplay and requests consumption"
        );

        check(
            !state.activity(WORLD_TOUCH, FULL_TOUCH, false, policy)
                .consume(),
            "Ordinary gameplay touch is not consumed"
        );

        check(
            state.activity(KEYBOARD_MOUSE, FULL_TOUCH, false, policy)
                .after() == STREAM_DECK,
            "Keyboard and mouse select Deck"
        );

        check(
            state.activity(WORLD_TOUCH, FULL_TOUCH, true, policy)
                .after() == HIDDEN,
            "Explicit Hide All cannot be overridden"
        );

        check(
            state.resolve(FULL_TOUCH, false, policy) == STREAM_DECK,
            "Unhide preserves previous automatic mode"
        );

        var disabled = new AutomaticHudMode.Policy(
            false, true, true, true, true
        );

        check(
            state.resolve(FULL_TOUCH, false, disabled) == FULL_TOUCH,
            "Disabled automation restores manual preference"
        );

        state.reset();

        check(
            state.resolve(FULL_TOUCH, false, policy) == FULL_TOUCH,
            "Manual selection clears temporary mode"
        );

        var custom = new AutomaticHudMode.Policy(
            true, false, true, false, true
        );

        check(
            !state.activity(CONTROLLER, FULL_TOUCH, false, custom)
                .changed(),
            "Controller switching independently configurable"
        );

        state.reset();

        check(
            !state.activity(WORLD_TOUCH, STREAM_DECK, false, custom)
                .changed(),
            "World restoration independently configurable"
        );

        var noConsume = new AutomaticHudMode.Policy(
            true, true, true, true, false
        );

        check(
            !state.activity(WORLD_TOUCH, STREAM_DECK, false, noConsume)
                .consume(),
            "Restore touch consumption independently configurable"
        );

        System.out.println("ALL AUTOMATIC HUD MODE TESTS PASSED");
    }
}
