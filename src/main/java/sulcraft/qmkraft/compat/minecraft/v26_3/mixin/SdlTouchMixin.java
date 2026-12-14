package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.core.input.TouchRuntime;
import sulcraft.qmkraft.compat.minecraft.v26_3.input.SdlTouchBackend;

@Mixin(Minecraft.class)
public abstract class SdlTouchMixin {

    @Inject(method = "runTick", at = @At("HEAD"))
    private void qmkraft$observeTouch(
        boolean advanceGameTime,
        CallbackInfo ci
    ) {
        TouchRuntime.register(SdlTouchBackend.INSTANCE);
        TouchRuntime.install();
    }
}
