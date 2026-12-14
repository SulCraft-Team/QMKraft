package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import net.minecraft.client.player.ClientInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
    targets = "dev.isxander.controlify.ingame.DualInput",
    remap = false
)
public abstract class DualInputDebugMixin extends ClientInput {

    @Inject(method = "tick", at = @At("TAIL"), remap = false)
    private void qmkraft$debugFinalInput(CallbackInfo ci) {
        if (!sulcraft.qmkraft.core.diagnostics.Diagnostics.movementTraceEnabled())
            return;

        var keys = this.keyPresses;
        var movement = this.getMoveVector();

        if (keys.jump() || keys.forward()
                || keys.backward() || keys.left()
                || keys.right()) {
            sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT,
    String.format(java.util.Locale.ROOT, "[QMKraft/Combined] jump=%b forward=%b shift=%b movement=(%.3f,%.3f)",
                keys.jump(),
                keys.forward(),
                keys.shift(),
                movement.x,
                movement.y)
);
        }
    }
}
