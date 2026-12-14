package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.gui.components.ChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay;

@Mixin(ChatComponent.class)
public abstract class ChatKeyboardHistoryMixin {

    @ModifyVariable(
        method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private int qmkraft$chatHeight(int height) {
        return Math.max(
            0, height - KeyboardOverlay.chatOffset()
        );
    }
}
