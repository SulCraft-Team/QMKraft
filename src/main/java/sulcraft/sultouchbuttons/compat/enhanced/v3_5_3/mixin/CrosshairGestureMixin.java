package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.touch.TouchPad;
import dev.isxander.controlify.touch.TouchTap;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TouchTap.class, remap = false)
public abstract class CrosshairGestureMixin {

    private static boolean sul$enabled() {
        return Boolean.getBoolean("sultouch.crosshairGestures")
            && TouchPad.tapMode();
    }

    @Inject(
        method = "pick(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/world/phys/HitResult;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void sul$vanillaPick(
        LocalPlayer player, Entity camera, float partialTicks,
        CallbackInfoReturnable<HitResult> cir
    ) {
        if (sul$enabled()) {
            cir.setReturnValue(null);
        }
    }

    @Inject(
        method = "pickAt",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void sul$crosshairTarget(
        LocalPlayer player, Entity camera,
        float partialTicks, float x, float y,
        CallbackInfoReturnable<HitResult> cir
    ) {
        if (sul$enabled()) {
            cir.setReturnValue(
                player.raycastHitResult(partialTicks, camera)
            );
        }
    }
}
