package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay;
import sulcraft.qmkraft.compat.minecraft.v26_3.osk.MinecraftKeyboardHost;

@Mixin(Screen.class)
public abstract class KeyboardViewportMixin {

    @WrapOperation(
        method = "extractRenderStateWithTooltipAndSubtitles",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
        )
    )
    private void qmkraft$panScreen(
            Screen screen,
            GuiGraphicsExtractor graphics,
            int mouseX, int mouseY,
            float partialTick,
            Operation<Void> original) {

        if (!KeyboardOverlay.enabled()) {
            original.call(
                screen, graphics,
                mouseX, mouseY, partialTick
            );
            return;
        }

        KeyboardOverlay.prepare(
            screen,
            graphics.guiWidth(),
            graphics.guiHeight()
        );

        int offset = KeyboardOverlay.upwardOffset();

        MinecraftKeyboardHost.clearObservation();

        if (offset == 0) {
            original.call(
                screen, graphics,
                mouseX, mouseY, partialTick
            );
            return;
        }

        graphics.pose().pushMatrix();

        try {
            graphics.pose().translate(0, -offset);

            original.call(
                screen, graphics,
                mouseX, mouseY + offset,
                partialTick
            );
        } finally {
            graphics.pose().popMatrix();
        }
    }
}
