package sulcraft.qmkraft.core.gesture;

/** Portable entity interaction priority. */
public final class EntityTapPolicy {

    public enum Preference {
        USE,
        ATTACK
    }

    private EntityTapPolicy() {}

    public static Preference resolve(
        boolean combatTarget,
        boolean interactionItem
    ) {
        return resolve(combatTarget, interactionItem, false);
    }

    public static Preference resolve(
        boolean combatTarget,
        boolean interactionItem,
        boolean attackItem
    ) {
        if (interactionItem)
            return Preference.USE;

        return (attackItem || combatTarget)
            ? Preference.ATTACK
            : Preference.USE;
    }
}
