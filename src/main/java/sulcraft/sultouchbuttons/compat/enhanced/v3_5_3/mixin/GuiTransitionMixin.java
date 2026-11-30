package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.touch.TouchPad;
import dev.isxander.controlify.touch.TouchInput;

import net.minecraft.client.gui.screens.Screen;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TouchPad.class, remap = false)
public abstract class GuiTransitionMixin {

    @Invoker("heldOver")
    private static void sulbuttons$heldOver(
        List<TouchInput.Finger> fingers
    ) {
        throw new AssertionError();
    }

    @Inject(
        method = "closeTapped",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;onClose()V",
            shift = At.Shift.BEFORE
        )
    )
    private static void sulbuttons$beforeClose(
        Screen screen,
        double guiX,
        double guiY,
        int button,
        CallbackInfoReturnable<Boolean> cir
    ) {
        sulbuttons$heldOver(TouchInput.fingers());
    }

    @Inject(
        method = "closeTapped",
        at = @At("RETURN")
    )
    private static void sulbuttons$afterClose(
        Screen screen,
        double guiX,
        double guiY,
        int button,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValue())
            return;

        var mouse = net.minecraft.client.Minecraft
            .getInstance().mouseHandler;

        var accumulator = (MouseAccumulatorAccessor) mouse;

        accumulator.sulbuttons$setAccumulatedDX(0.0);
        accumulator.sulbuttons$setAccumulatedDY(0.0);
    }
}
