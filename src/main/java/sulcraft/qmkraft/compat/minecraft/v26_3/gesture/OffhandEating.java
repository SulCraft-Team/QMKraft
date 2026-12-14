package sulcraft.qmkraft.compat.minecraft.v26_3.gesture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import sulcraft.qmkraft.core.gesture.MiningGesture;
import sulcraft.qmkraft.core.settings.InputSettings;
import sulcraft.qmkraft.core.settings.InputSettings.Option;

/** Owns only the offhand use started by this adapter, never inventory state. */
public final class OffhandEating {
    private static LocalPlayer owner;
    private static MultiPlayerGameMode ownerMode;
    private static ItemStack main = ItemStack.EMPTY, food = ItemStack.EMPTY;
    private static long gesture;
    private static boolean miningOwner;
    private static int cooldown, remaining;
    private OffhandEating() {}

    private static boolean enabled() {
        var settings = InputSettings.current();
        return settings.get(Option.AUTO_EAT);
    }
    private static boolean resume() {
        return InputSettings.current().get(Option.RESUME_MINING);
    }
    private static boolean sameFood(ItemStack a, ItemStack b) {
        return !a.isEmpty() && !b.isEmpty() && ItemStack.isSameItem(a, b)
            && java.util.Objects.equals(a.get(DataComponents.FOOD), b.get(DataComponents.FOOD))
            && java.util.Objects.equals(a.get(DataComponents.CONSUMABLE), b.get(DataComponents.CONSUMABLE));
    }
    private static boolean ownsUse(Minecraft mc) {
        return owner != null && mc.player == owner && mc.gameMode == ownerMode
            && owner.isUsingItem() && owner.getUsedItemHand() == InteractionHand.OFF_HAND
            && sameFood(food, owner.getUseItem());
    }
    private static boolean valid(Minecraft mc) {
        return enabled() && mc.player != null && mc.gameMode != null && mc.level != null
            && mc.gui.screen() == null && mc.player.isAlive() && !mc.player.isSpectator()
            && !mc.player.getAbilities().instabuild
            && mc.isWindowActive();
    }
    private static boolean continuing(Minecraft mc) {
        return valid(mc) && ownsUse(mc)
            && (miningOwner
                ? MiningGesture.active()
                    && gesture == MiningGesture.generation()
                : !mc.options.keyAttack.isDown())
            && ItemStack.isSameItem(main, owner.getMainHandItem())
            && sameFood(food, owner.getOffhandItem()) && remaining > 0;
    }
    /** Only the vanilla release caused by an unheld USE key is suppressed. */
    public static boolean retainUse(Minecraft mc) {
        return continuing(mc);
    }
    private static void finish(boolean resumeGesture) {
        if (miningOwner) {
            MiningGesture.finish(gesture, resumeGesture);
        }

        miningOwner = false;
        owner = null;
        ownerMode = null;
        main = food = ItemStack.EMPTY;
        remaining = 0;
        cooldown = 20;
    }
    public static void tick(Minecraft mc) {
        if (cooldown > 0) cooldown--;
        if (owner != null) {
            // A manually held USE takes ownership; do not release the player's use.
            if (ownsUse(mc) && mc.options.keyUse.isDown()) {
                finish(resume());
                return;
            }
            if (!ownsUse(mc)) {
                finish(resume());
                return;
            }
            if (!continuing(mc)) {
                mc.gameMode.releaseUsingItem(owner);
                finish(resume());
                return;
            }
            remaining--;
            return;
        }
        if (!valid(mc) || cooldown > 0
                || MiningGesture.suspended()
                || mc.player.isUsingItem()
                || mc.options.keyUse.isDown()) {
            return;
        }

        boolean mining = MiningGesture.active()
            && mc.options.keyAttack.isDown()
            && mc.hitResult != null
            && mc.hitResult.getType() == HitResult.Type.BLOCK;

        // Never interrupt an unrelated manual attack.
        if (mc.options.keyAttack.isDown() && !mining) {
            return;
        }
        var player = mc.player;
        var stack = player.getOffhandItem();
        var consumable = stack.get(DataComponents.CONSUMABLE);
        if (consumable == null || !FoodEligibility.canAutoEat(player, stack)) return;
        var originalMain = player.getMainHandItem().copy();
        var originalFood = stack.copy();
        cooldown = 20;
        if (mining) {
            mc.gameMode.stopDestroyBlock();
        }
        mc.gameMode.useItem(player, InteractionHand.OFF_HAND);
        if (!player.isUsingItem() || player.getUsedItemHand() != InteractionHand.OFF_HAND
                || !sameFood(originalFood, player.getUseItem())) return;
        owner = player;
        ownerMode = mc.gameMode;
        main = originalMain;
        food = originalFood;
        miningOwner = mining;
        gesture = MiningGesture.generation();
        remaining = Math.max(1, consumable.consumeTicks()) + 40;
        if (miningOwner) {
            MiningGesture.suspend();
        }
    }
}
