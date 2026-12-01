package sulcraft.qmkraft.compat.minecraft.v26_3.gesture;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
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

    public static GesturePolicy.Mode resolve(LocalPlayer player) {
        return GesturePolicy.resolve(
            classify(player.getMainHandItem(), player),
            classify(player.getOffhandItem(), player)
        );
    }
}
