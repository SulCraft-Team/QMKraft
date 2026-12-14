package sulcraft.qmkraft.compat.minecraft.v26_3.input;

/**
 * Independent world-action input state.
 *
 * Touch holds and click queues never overwrite
 * physical keyboard or controller input.
 */
public final class NativeWorldActions {

    private NativeWorldActions() {}

    private static final class Action {
        boolean down;
        int clicks;
    }

    private static final Action ATTACK = new Action();
    private static final Action USE = new Action();

    private static Action action(String key) {
        return switch (key) {
            case "key.attack" -> ATTACK;
            case "key.use" -> USE;
            default -> null;
        };
    }

    public static void setDown(String key, boolean down) {
        var action = action(key);

        if (action == null) return;

        if (down && !action.down) {
            action.clicks++;
        }

        action.down = down;
    }

    public static void tap(String key) {
        var action = action(key);

        if (action == null) return;

        action.clicks++;
        action.down = true;
    }

    public static boolean isDown(String key) {
        var action = action(key);

        return action != null && action.down;
    }

    public static boolean consumeClick(String key) {
        var action = action(key);

        if (action == null || action.clicks == 0)
            return false;

        action.clicks--;
        return true;
    }

    public static void clear() {
        ATTACK.down = false;
        ATTACK.clicks = 0;

        USE.down = false;
        USE.clicks = 0;
    }
}
