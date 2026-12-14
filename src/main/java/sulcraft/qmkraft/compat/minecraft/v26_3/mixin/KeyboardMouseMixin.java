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
import sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeMenuButtons;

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

        var mc = Minecraft.getInstance();
        var mouse = mc.mouseHandler;

        double x = mouse.getScaledXPos(mc.getWindow());
        double y = mouse.getScaledYPos(mc.getWindow());

        if (action == 0) {
            boolean menu = NativeMenuButtons.releaseChatClose(x, y);
            boolean keyboard = KeyboardOverlay.release(x, y);
            boolean container =
                sulcraft.qmkraft.compat.minecraft.v26_3
                    .layout.ContainerCloseButton.release(x, y);

            if (menu || keyboard || container)
                ci.cancel();

            return;
        }

        if (action != 1)
            return;

        if (NativeMenuButtons.pressChatClose(x, y)) {
            ci.cancel();
            return;
        }

        if (KeyboardOverlay.enabled()
                && KeyboardOverlay.press(x, y)) {
            ci.cancel();
            return;
        }

        if (sulcraft.qmkraft.compat.minecraft.v26_3
                .layout.ContainerCloseButton.press(x, y)) {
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
