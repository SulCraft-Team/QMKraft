package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.MouseHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay;

@Mixin(MouseHandler.class)
public abstract class KeyboardViewportMouseMixin {

    @WrapOperation(
        method = {
            "onButton",
            "onScroll",
            "handleAccumulatedMovement"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/MouseHandler;getScaledYPos(Lcom/mojang/blaze3d/platform/Window;)D"
        )
    )
    private double qmkraft$translateGuiMouse(
            MouseHandler mouse,
            Window window,
            Operation<Double> original) {

        return original.call(mouse, window)
            + KeyboardOverlay.upwardOffset();
    }
}
