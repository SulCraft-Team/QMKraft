package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.controller.ControllerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.compat.enhanced.v3_5_3.CustomKeyCleanup;

@Mixin(value = Controlify.class, remap = false)
public abstract class ControllerCleanupMixin {

    @Inject(
        method = "setCurrentController",
        at = @At("HEAD")
    )
    private void sulbuttons$beforeControllerChange(
        ControllerEntity next,
        boolean changeInputMode,
        CallbackInfo ci
    ) {
        var current = ((Controlify) (Object) this)
            .getCurrentController().orElse(null);

        var touchscreen = TouchPadAccessor.sulbuttons$entity();

        if (touchscreen != null
                && current == touchscreen
                && next != touchscreen) {

            CustomKeyCleanup.releaseAll();
            if (!sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWidgetRouting.enabled())
                WidgetRuntime.registry().clearClaims();
        }
    }
}
