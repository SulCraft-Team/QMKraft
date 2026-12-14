package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchPad",
    remap = false
)
public abstract class TouchStickRenderMixin {

    @Inject(
        method = "drawStick",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private static void qmkraft$hideEnhancedStick(
        CallbackInfo ci
    ) {
        ci.cancel();
    }
}
