package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchButtons",
    remap = false
)
public abstract class TouchHotbarOutputMixin {

    @Inject(
        method = "takeSlot()I",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void qmkraft$neutralSlot(
        CallbackInfoReturnable<Integer> cir
    ) {
        cir.setReturnValue(-1);
    }
}
