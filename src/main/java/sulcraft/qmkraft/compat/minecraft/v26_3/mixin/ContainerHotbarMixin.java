package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.compat.minecraft.v26_3
    .layout.ContainerHotbarRenderer;

@Mixin(Screen.class)
public abstract class ContainerHotbarMixin {

    @Inject(
        method = "extractRenderStateWithTooltipAndSubtitles",
        at = @At("TAIL")
    )
    private void qmkraft$containerHotbar(
        GuiGraphicsExtractor graphics,
        int mouseX,
        int mouseY,
        float partialTick,
        CallbackInfo ci
    ) {
        if ((Object) this instanceof AbstractContainerScreen<?> screen) {
            ContainerHotbarRenderer.render(graphics);
        }

        sulcraft.qmkraft.compat.minecraft.v26_3
            .layout.ContainerCloseButton.render(
                graphics, (Screen) (Object) this
            );
    }
}
