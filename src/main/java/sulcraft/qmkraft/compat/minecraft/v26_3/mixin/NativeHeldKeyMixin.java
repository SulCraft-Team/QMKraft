package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeHeldKeys;

@Mixin(KeyMapping.class)
public abstract class NativeHeldKeyMixin {

    @Inject(
        method = "isDown",
        at = @At("RETURN"),
        cancellable = true
    )
    private void qmkraft$mergeTouchHold(
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (cir.getReturnValue()) return;

        var mc = Minecraft.getInstance();

        if (mc == null ||
            mc.player == null ||
            mc.gui.screen() != null ||
            !mc.isWindowActive()) return;

        var key = (KeyMapping) (Object) this;

        if (NativeHeldKeys.isDown(key.getName())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
        method = "consumeClick",
        at = @At("RETURN"),
        cancellable = true
    )
    private void qmkraft$consumeWorldClick(
        CallbackInfoReturnable<Boolean> cir
    ) {
        // Preserve all original physical input.
        if (cir.getReturnValue()) return;

        var mc = Minecraft.getInstance();

        if (mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive()) {
            return;
        }

        var key = (KeyMapping) (Object) this;

        if (sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeWidgetClicks.consume(key.getName())) {
            cir.setReturnValue(true);
            return;
        }

        if (sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeWorldActions.consumeClick(
                    key.getName()
                )) {
            cir.setReturnValue(true);
        }
    }
}
