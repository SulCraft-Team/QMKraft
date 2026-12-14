package sulcraft.qmkraft.compat.minecraft.v26_3.gesture;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import sulcraft.qmkraft.core.gesture.GesturePolicy;
import sulcraft.qmkraft.core.gesture.GesturePolicy.ItemRole;

public final class HeldItemClassifier {
    private HeldItemClassifier() {}

    public static ItemRole classify(
            ItemStack stack, LocalPlayer player) {

        if (stack.isEmpty()) {
            return ItemRole.EMPTY;
        }

        // Deliberate eating is governed only by vanilla permission.
        if (stack.get(DataComponents.FOOD) != null) {
            return FoodEligibility.canUseFoodGesture(player, stack)
                ? ItemRole.CONTINUOUS_USE : ItemRole.OTHER;
        }

        if (stack.getUseDuration(player) > 0) {
            return ItemRole.CONTINUOUS_USE;
        }

        if (stack.is(ItemTags.SWORDS)) {
            return ItemRole.MELEE_WEAPON;
        }

        if (stack.get(DataComponents.TOOL) != null) {
            return ItemRole.OTHER;
        }

        if (stack.get(DataComponents.WEAPON) != null) {
            return ItemRole.MELEE_WEAPON;
        }

        return ItemRole.OTHER;
    }

    /** foodHand is non-null only if food is the selected hold action. */
    public record Selection(GesturePolicy.Mode mode, InteractionHand foodHand) {}

    public static Selection select(LocalPlayer player) {
        var main = player.getMainHandItem();
        var off = player.getOffhandItem();
        var mainRole = classify(main, player);
        var offRole = classify(off, player);
        var mode = GesturePolicy.resolve(mainRole, offRole);
        InteractionHand foodHand = null;
        if (mode == GesturePolicy.Mode.HOLD_USE) {
            boolean mainSelected = mainRole == ItemRole.CONTINUOUS_USE;
            var selected = mainSelected ? main : off;
            if (selected.get(DataComponents.FOOD) != null) {
                foodHand = mainSelected ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            }
        }
        return new Selection(mode, foodHand);
    }

    public static GesturePolicy.Mode resolve(LocalPlayer player) {
        return select(player).mode();
    }
}
