package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.touch.TouchPad;


import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.compat.minecraft.v26_3
    .input.NativeWorldActions;

@Mixin(value = TouchPad.class, remap = false)
public abstract class NativeWorldOutputMixin {

    @Inject(method = "frame", at = @At("RETURN"))
    private static void qmkraft$clearWorldOutput(
        CallbackInfo ci
    ) {
        var mc = Minecraft.getInstance();

        sulcraft.qmkraft.compat.minecraft.v26_3
            .input.NativeWorldGestureRuntime.legacyTapMode(
                TouchPad.active() && TouchPad.tapMode()
            );


        if (!TouchPad.active()
                || !TouchPad.tapMode()
                || mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive()) {
            NativeWorldActions.clear();
        }
    }
}
