package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import sulcraft.qmkraft.core.settings.InputSettings;
import sulcraft.qmkraft.core.settings.InputSettings.Option;
import dev.isxander.controlify.touch.TouchPad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TouchPad.class, remap = false)
public abstract class CrosshairVisibilityMixin {

    @Inject(
        method = "tapMode",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void sul$showCrosshair(
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValue()
            || !InputSettings.current().get(Option.CROSSHAIR)) {
            return;
        }

        boolean renderingCrosshair = StackWalker.getInstance()
            .walk(frames -> frames.limit(8).anyMatch(frame ->
                frame.getClassName().equals(
                    "net.minecraft.client.gui.Hud"
                ) && frame.getMethodName().equals(
                    "extractCrosshair"
                )
            ));

        if (renderingCrosshair) {
            cir.setReturnValue(false);
        }
    }
}
