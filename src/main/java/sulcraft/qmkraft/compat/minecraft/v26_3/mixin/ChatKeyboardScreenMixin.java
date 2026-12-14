package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.screens.ChatScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay;

@Mixin(ChatScreen.class)
public abstract class ChatKeyboardScreenMixin {

    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"
        )
    )
    private void qmkraft$moveChatBackground(
            GuiGraphicsExtractor graphics,
            int x1, int y1, int x2, int y2,
            int color, Operation<Void> original) {

        int offset = KeyboardOverlay.chatOffset();

        original.call(
            graphics,
            x1, y1 - offset,
            x2, y2 - offset,
            color
        );
    }

    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/CommandSuggestions;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"
        )
    )
    private void qmkraft$moveSuggestions(
            CommandSuggestions suggestions,
            GuiGraphicsExtractor graphics,
            int mouseX, int mouseY,
            Operation<Void> original) {

        int offset = KeyboardOverlay.chatOffset();

        graphics.pose().pushMatrix();

        try {
            graphics.pose().translate(0, -offset);

            original.call(
                suggestions, graphics,
                mouseX, mouseY + offset
            );
        } finally {
            graphics.pose().popMatrix();
        }
    }
}
