package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay;

@Mixin(Screen.class)
public abstract class KeyboardOverlayMixin {
    @Inject(
        method = "extractRenderStateWithTooltipAndSubtitles",
        at = @At("HEAD")
    )
    private void qmkraft$beginKeyboardFrame(
            GuiGraphicsExtractor graphics,
            int mouseX, int mouseY,
            float partialTick, CallbackInfo ci) {

        KeyboardOverlay.avoidFocusedField(
            (Screen) (Object) this,
            graphics.guiWidth(),
            graphics.guiHeight()
        );

        sulcraft.qmkraft.compat.minecraft.v26_3.osk
            .MinecraftKeyboardHost.clearObservation();
    }


    @Inject(
        method = "extractRenderStateWithTooltipAndSubtitles",
        at = @At("TAIL")
    )
    private void qmkraft$keyboard(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick,
            CallbackInfo ci) {

        if (KeyboardOverlay.enabled()) {
            KeyboardOverlay.render(
                (Screen) (Object) this,
                graphics
            );
        }

        sulcraft.qmkraft.compat.minecraft.v26_3
            .input.NativeMenuButtons.renderChatClose(graphics);
    }
}
