package sulcraft.qmkraft.compat.minecraft.v26_3.gesture;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class TargetInteractionPolicy {

    public enum Preference {
        DEFAULT,
        USE,
        ATTACK
    }

    private TargetInteractionPolicy() {}

    public static Preference tap(
        LocalPlayer player,
        HitResult hit
    ) {
        if (player == null || hit == null)
            return Preference.DEFAULT;

        if (hit instanceof EntityHitResult entityHit) {
            var entity = entityHit.getEntity();

            // Armor stands are interactive equipment displays.
            // Explicit attack remains available for removal.
            if (entity instanceof ArmorStand) {
                var role = HeldItemClassifier.classify(
                    player.getMainHandItem(),
                    player
                );

                return role ==
                    sulcraft.qmkraft.core.gesture.GesturePolicy
                        .ItemRole.MELEE_WEAPON
                    ? Preference.ATTACK
                    : Preference.USE;
            }
        }

        return Preference.DEFAULT;
    }
}
