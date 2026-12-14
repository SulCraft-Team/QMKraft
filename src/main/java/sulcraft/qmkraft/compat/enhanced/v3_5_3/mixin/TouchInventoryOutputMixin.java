package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchButtons",
    remap = false
)
public abstract class TouchInventoryOutputMixin {

    @Inject(
        method = "buttonMask(J)I",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void qmkraft$neutralInventory(
        long now,
        CallbackInfoReturnable<Integer> cir
    ) {
        // SDL3 NORTH, from Enhanced's touch controls only.
        cir.setReturnValue(cir.getReturnValue() & ~(1 << 3));
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Ldev/isxander/controlify/touch/TouchPad$View;hotbar()Z"
        ),
        remap = false
    )
    private static boolean qmkraft$hideInventory(
        @Coerce Object view
    ) {
        return false;
    }
}
