package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import sulcraft.qmkraft.compat.minecraft.v26_3.layout.HotbarGeometry;

@Mixin(MouseHandler.class)
public abstract class ContainerInventoryButtonMixin {

    private static boolean qmkraft$trace() {
        return java.nio.file.Files.exists(
            java.nio.file.Path.of(
                "config/qmkraft/gui-input-trace"
            )
        );
    }

    @org.spongepowered.asm.mixin.injection.Inject(
        method = "onButton",
        at = @At("HEAD")
    )
    private void qmkraft$traceMouse(
        long window,
        net.minecraft.client.input.MouseButtonInfo info,
        int action,
        org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci
    ) {
        if (!qmkraft$trace())
            return;

        var mc = Minecraft.getInstance();

        sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/GuiInput] MouseHandler action="
            + action
            + " button=" + info
            + " screen=" + mc.gui.screen()
            + " grabbed=" + mc.mouseHandler.isMouseGrabbed()
        );
    }


    @WrapOperation(
        method = "onButton",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"
        )
    )
    private boolean qmkraft$closeContainer(
        Screen screen,
        MouseButtonEvent event,
        boolean doubleClick,
        Operation<Boolean> original
    ) {
        var mc = Minecraft.getInstance();

        if (screen instanceof AbstractContainerScreen<?>
                && screen == mc.gui.screen()
                && mc.player != null
                && !mc.player.isSpectator()
                && screen.shouldCloseOnEsc()
                && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {

            var window = mc.getWindow();

            var bounds = HotbarGeometry.inventory(
                window.getGuiScaledWidth(),
                window.getGuiScaledHeight()
            );

            if (bounds != null && bounds.contains(
                    (float) event.x(),
                    (float) event.y()
                )) {

                screen.onClose();

                sulcraft.qmkraft.core.diagnostics.Diagnostics.debug(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/Hotbar] Container closed"
                );

                return true;
            }
        }



        if (qmkraft$trace()) {
            sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/GuiInput] Screen click x="
                + event.x()
                + " y=" + event.y()
                + " button=" + event.button()
            );
        }

        boolean handled =
            original.call(screen, event, doubleClick);

        if (qmkraft$trace()) {
            sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/GuiInput] Screen handled=" + handled
            );
        }

        return handled;

    }
}
