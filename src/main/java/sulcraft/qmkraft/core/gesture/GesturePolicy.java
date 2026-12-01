package sulcraft.qmkraft.core.gesture;

public final class GesturePolicy {
    public enum ItemRole {
        EMPTY,
        CONTINUOUS_USE,
        MELEE_WEAPON,
        OTHER
    }

    public enum Mode {
        HOLD_ATTACK,
        HOLD_USE
    }

    private GesturePolicy() {}

    public static Mode resolve(ItemRole main, ItemRole off) {
        if (main == ItemRole.CONTINUOUS_USE) {
            return Mode.HOLD_USE;
        }

        if (main == ItemRole.EMPTY
                || main == ItemRole.MELEE_WEAPON) {
            if (off == ItemRole.CONTINUOUS_USE) {
                return Mode.HOLD_USE;
            }
        }

        return Mode.HOLD_ATTACK;
    }
}
