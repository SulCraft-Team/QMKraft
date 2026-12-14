package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;

import com.mojang.blaze3d.platform.InputConstants;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay;

@Mixin(value = MouseHandler.class, priority = 1200)
public abstract class KeyboardMouseMixin {
    @Inject(
        method = "onButton",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$keyboardButton(
            long window, MouseButtonInfo info,
            int action, CallbackInfo ci) {

        if (info.button() != InputConstants.MOUSE_BUTTON_LEFT)
            return;

        if (action == 0) {
            if (KeyboardOverlay.release())
                ci.cancel();

            return;
        }

        if (!KeyboardOverlay.enabled())
            return;

        var mc = Minecraft.getInstance();
        var mouse = mc.mouseHandler;

        if (KeyboardOverlay.press(
                mouse.getScaledXPos(mc.getWindow()),
                mouse.getScaledYPos(mc.getWindow()))) {
            ci.cancel();
        }
    }

    @Inject(
        method = "onScroll",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$keyboardScroll(
            long window, double x, double y,
            CallbackInfo ci) {

        if (!KeyboardOverlay.enabled())
            return;

        var mc = Minecraft.getInstance();

        if (KeyboardOverlay.covers(
                mc.mouseHandler.getScaledXPos(mc.getWindow()),
                mc.mouseHandler.getScaledYPos(mc.getWindow()))) {
            ci.cancel();
        }
    }
}
