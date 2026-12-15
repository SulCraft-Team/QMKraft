package sulcraft.qmkraft.compat.minecraft.v26_3.gesture;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import sulcraft.qmkraft.core.gesture.EntityTapPolicy;

public final class TargetInteractionPolicy {

    public enum Preference {
        DEFAULT,
        USE,
        ATTACK
    }

    private TargetInteractionPolicy() {}

    private static boolean interactionItem(
        Entity entity,
        ItemStack stack
    ) {
        if (stack.isEmpty() || entity instanceof Player)
            return false;

        // Explicit interaction intent takes priority over combat.
        if (entity instanceof LivingEntity
                && (stack.is(Items.NAME_TAG)
                    || stack.is(Items.LEAD))) {
            return true;
        }

        if (entity instanceof net.minecraft.world.entity.monster.piglin.Piglin
                && stack.is(Items.GOLD_INGOT)) {
            return true;
        }

        if (entity instanceof net.minecraft.world.entity.monster.zombie.ZombieVillager
                && stack.is(Items.GOLDEN_APPLE)) {
            return true;
        }

        if (entity instanceof net.minecraft.world.entity.monster.skeleton.Bogged
                && stack.is(Items.SHEARS)) {
            return true;
        }

        return false;
    }

    private static boolean attackItem(ItemStack stack) {
        return !stack.isEmpty()
            && (stack.is(ItemTags.SWORDS)
                || stack.is(ItemTags.AXES)
                || stack.get(DataComponents.WEAPON) != null);
    }

    public static Preference tap(
        LocalPlayer player,
        HitResult hit
    ) {
        if (player == null
                || !(hit instanceof EntityHitResult entityHit)) {
            return Preference.DEFAULT;
        }

        var entity = entityHit.getEntity();

        boolean combatTarget =
            entity instanceof Enemy
            || entity instanceof Player
            || entity instanceof Projectile;

        var main = player.getMainHandItem();
        var off = player.getOffhandItem();

        boolean attack = attackItem(main);

        boolean interaction =
            interactionItem(entity, main)
            || (!attack && interactionItem(entity, off));

        return EntityTapPolicy.resolve(
            combatTarget, interaction, attack
        ) == EntityTapPolicy.Preference.USE
            ? Preference.USE
            : Preference.ATTACK;
    }
}
