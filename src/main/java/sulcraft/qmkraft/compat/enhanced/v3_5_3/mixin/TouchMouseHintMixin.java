package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.touch.TouchPad;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.compat.minecraft.v26_3.input.SdlTouchSource;

@Mixin(value = TouchPad.class, remap = false)
public abstract class TouchMouseHintMixin {

    @Inject(
        method = "hint",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void qmkraft$finishMouseClick(
        String value,
        CallbackInfo ci
    ) {
        if ("0".equals(value)
                && SdlTouchSource.touchMousePressed()) {

            // SDL must finish the GUI click before emulation
            // is disabled. Enhanced retries on its next frame.
            ci.cancel();
        }
    }
}
