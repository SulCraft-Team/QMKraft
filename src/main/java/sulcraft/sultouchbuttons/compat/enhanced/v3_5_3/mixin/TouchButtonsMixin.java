package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.touch.TouchInput;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.TouchAdapter;

import java.util.List;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchButtons",
    remap = false
)
public abstract class TouchButtonsMixin {

    @Inject(method = "claim", at = @At("RETURN"),
            cancellable = true)
    private static void sulbuttons$claim(
        TouchInput.Finger finger,
        @Coerce Object view,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValue() && TouchAdapter.claim(finger)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "owns", at = @At("RETURN"),
            cancellable = true)
    private static void sulbuttons$owns(
        @Coerce Object key,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (cir.getReturnValue()) return;

        FingerKeyAccessor access = (FingerKeyAccessor) key;

        if (TouchAdapter.owns(
                access.sulbuttons$touchId(),
                access.sulbuttons$fingerId())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "update", at = @At("HEAD"))
    private static void sulbuttons$update(
        List<TouchInput.Finger> fingers,
        @Coerce Object view,
        CallbackInfoReturnable<float[]> cir
    ) {
        TouchAdapter.update(fingers);
    }

    @Inject(method = "letGo", at = @At("HEAD"))
    private static void sulbuttons$clear(CallbackInfo ci) {
        TouchAdapter.clear();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private static void sulbuttons$render(
        GuiGraphicsExtractor graphics,
        @Coerce Object view,
        boolean placedOnly,
        CallbackInfo ci
    ) {
        if (!placedOnly) TouchAdapter.render(graphics);
    }
}
