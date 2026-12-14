package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.touch.TouchPad;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class TouchGuiHintMixin {

    @Inject(method = "setScreen", at = @At("TAIL"))
    private void qmkraft$enableGuiTouch(
        Screen next,
        CallbackInfo ci
    ) {
        if (TouchPad.active()
                && ((Gui) (Object) this).screen() != null) {

            TouchPadAccessor.qmkraft$touchMouseHint("1");
        }
    }
}
