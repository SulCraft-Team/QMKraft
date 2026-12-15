package sulcraft.qmkraft.compat.steamify.v1_4_1.mixin;

import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
    targets = "com.rousev.steamify.Keyboard",
    remap = false
)
public abstract class SteamifyKeyboardMixin {

    @Inject(
        method = "visible",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$keyboardOwnership(
        Screen screen,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!Boolean.getBoolean("qmkraft.steamifyOsk"))
            cir.setReturnValue(false);
    }
}
