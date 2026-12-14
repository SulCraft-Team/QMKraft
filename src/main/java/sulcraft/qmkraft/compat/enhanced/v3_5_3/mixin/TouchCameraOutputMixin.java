package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchPad",
    remap = false
)
public abstract class TouchCameraOutputMixin {

    @ModifyArg(
        method = "frame",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"
        ),
        index = 0,
        remap = false
    )
    private static double qmkraft$neutralYaw(double yaw) {
        return 0.0;
    }

    @ModifyArg(
        method = "frame",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"
        ),
        index = 1,
        remap = false
    )
    private static double qmkraft$neutralPitch(double pitch) {
        return 0.0;
    }
}
