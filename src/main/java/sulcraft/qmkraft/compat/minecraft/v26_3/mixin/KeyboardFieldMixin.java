package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay;
import sulcraft.qmkraft.compat.minecraft.v26_3.osk.MinecraftKeyboardHost;

@Mixin(AbstractWidget.class)
public abstract class KeyboardFieldMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void qmkraft$observeField(
            GuiGraphicsExtractor graphics,
            int mouseX, int mouseY,
            float partialTick, CallbackInfo ci) {

        if (!KeyboardOverlay.enabled())
            return;

        var widget = (AbstractWidget) (Object) this;

        if (widget.visible && widget.isFocused()) {
            MinecraftKeyboardHost.observe(
                Minecraft.getInstance().gui.screen(),
                widget
            );
        }
    }
}
