package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.Controlify;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.compat.enhanced.v3_5_3.DirectTouchScreen;

@Mixin(value = Controlify.class, remap = false)
public abstract class TouchCursorMixin {

    @Inject(
        method = "hideMouse",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$keepDirectPointer(
        boolean hide,
        boolean moveMouse,
        CallbackInfo ci
    ) {
        if (!hide || !DirectTouchScreen.active())
            return;

        ((Controlify) (Object) this)
            .hideMouse(false, false);

        ci.cancel();
    }

    @Inject(
        method = "showCursorTemporarily",
        at = @At("HEAD")
    )
    private void qmkraft$preventCursorWarp(
        CallbackInfo ci
    ) {
        if (!DirectTouchScreen.active())
            return;

        var controlify = (Controlify) (Object) this;

        if (controlify.virtualMouseHandler() != null) {
            controlify.virtualMouseHandler()
                .disableVirtualMouse();
        }
    }
}
