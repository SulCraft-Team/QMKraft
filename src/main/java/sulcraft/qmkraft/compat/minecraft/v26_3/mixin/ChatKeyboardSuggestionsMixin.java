package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay;

@Mixin(CommandSuggestions.class)
public abstract class ChatKeyboardSuggestionsMixin {

    @Shadow @Final
    private Screen screen;

    @WrapOperation(
        method = "mouseClicked",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/input/MouseButtonEvent;y()D"
        )
    )
    private double qmkraft$alignedSuggestionClick(
            MouseButtonEvent event,
            Operation<Double> original) {

        double y = original.call(event);

        if (screen == Minecraft.getInstance().gui.screen())
            y += KeyboardOverlay.chatOffset();

        return y;
    }
}
