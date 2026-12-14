package sulcraft.qmkraft.core.gesture;

/** Nutrition-based policy, independent of Minecraft's item representation. */
public final class FoodPolicy {
    private FoodPolicy() {}

    public static boolean shouldUseFoodGesture(boolean smartEating, int hunger,
                                               int nutrition, boolean canConsume) {
        // Deliberate eating always follows vanilla permission.
        return canConsume;
    }
    public static boolean shouldAutoEat(
        boolean smartEating,
        int hunger,
        float saturation,
        int nutrition,
        float saturationGain,
        boolean ordinaryFood,
        boolean canConsume
    ) {
        if (!ordinaryFood || !canConsume
                || hunger < 0 || hunger >= 20
                || nutrition <= 0) {
            return false;
        }

        if (!smartEating) {
            return true;
        }

        if (!shouldEat(hunger, nutrition, true, true)) {
            return false;
        }

        // Vanilla caps saturation at the resulting food level.
        int resultingHunger = Math.min(20, hunger + nutrition);

        return saturation + saturationGain
            <= resultingHunger + 0.0001f;
    }

    public static boolean shouldEat(int hunger, int nutrition,
                                    boolean ordinaryFood, boolean canConsume) {
        return ordinaryFood && canConsume && hunger >= 0 && hunger < 20
            && nutrition > 0 && nutrition <= 20 - hunger;
    }
}
