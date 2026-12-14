package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.compat.minecraft.v26_3
    .input.NativeWorldGestureRuntime;

@Mixin(Gui.class)
public abstract class GuiTouchBoundaryMixin {

    @Inject(method = "setScreen", at = @At("HEAD"))
    private void qmkraft$screenTransition(
        Screen next, CallbackInfo ci
    ) {
        var current = ((Gui) (Object) this).screen();

        if (current != next) {
            sulcraft.qmkraft.compat.minecraft.v26_3
                .input.CameraBoundary.advance();
            sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay.restoreFieldPosition();
            sulcraft.qmkraft.compat.minecraft.v26_3
                .layout.ContainerCloseButton.screenBoundary();

            NativeWorldGestureRuntime.screenBoundary();
            sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeHotbarRuntime.screenBoundary();

        }
    }
}
