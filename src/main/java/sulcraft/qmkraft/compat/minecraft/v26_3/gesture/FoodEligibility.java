package sulcraft.qmkraft.compat.minecraft.v26_3.gesture;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import sulcraft.qmkraft.core.gesture.FoodPolicy;
import sulcraft.qmkraft.core.settings.InputSettings;
import sulcraft.qmkraft.core.settings.InputSettings.Option;

/** Minecraft adapter for the shared, game-independent nutrition policy. */
public final class FoodEligibility {
    private FoodEligibility() {}

    public static boolean canUseFoodGesture(LocalPlayer player, ItemStack stack) {
        var food = stack.get(DataComponents.FOOD);
        var consumable = stack.get(DataComponents.CONSUMABLE);
        if (food == null || consumable == null) return false;
        return FoodPolicy.shouldUseFoodGesture(
            InputSettings.current().get(Option.SMART_EATING),
            player.getFoodData().getFoodLevel(), food.nutrition(),
            consumable.canConsume(player, stack));
    }

    public static boolean canAutoEat(LocalPlayer player, ItemStack stack) {
        return eligible(player, stack, true);
    }

    private static boolean eligible(LocalPlayer player, ItemStack stack, boolean automatic) {
        var food = stack.get(DataComponents.FOOD);
        var consumable = stack.get(DataComponents.CONSUMABLE);
        if (food == null || consumable == null) return false;

        // Automated use is more conservative than a deliberate food hold.
        boolean permitted = !automatic || (!food.canAlwaysEat()
            && consumable.onConsumeEffects().isEmpty()
            && consumable.animation() == ItemUseAnimation.EAT);
        var data = player.getFoodData();

        return FoodPolicy.shouldAutoEat(
            InputSettings.current().get(Option.SMART_EATING),
            data.getFoodLevel(),
            data.getSaturationLevel(),
            food.nutrition(),
            food.saturation(),
            permitted,
            consumable.canConsume(player, stack)
        );
    }
}
