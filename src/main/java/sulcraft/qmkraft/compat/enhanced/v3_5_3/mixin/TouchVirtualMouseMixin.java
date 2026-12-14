package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.virtualmouse.VirtualMouseHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import sulcraft.qmkraft.compat.enhanced.v3_5_3.DirectTouchScreen;

@Mixin(value = VirtualMouseHandler.class, remap = false)
public abstract class TouchVirtualMouseMixin {

    @Inject(
        method = "requiresVirtualMouse",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$directScreen(
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (DirectTouchScreen.active()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
        method = "enableVirtualMouse",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$preventVirtualMouse(
        CallbackInfo ci
    ) {
        if (DirectTouchScreen.active()) {
            ci.cancel();
        }
    }

    @Inject(
        method = "updateMouse",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$preventVirtualMovement(
        CallbackInfo ci
    ) {
        if (!DirectTouchScreen.active())
            return;

        var handler = (VirtualMouseHandler) (Object) this;

        handler.disableVirtualMouse();

        ci.cancel();
    }
}
