package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchPad",
    remap = false
)
public abstract class TouchStickOutputMixin {

    @ModifyVariable(
        method = "writeStick(FFZ)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0,
        remap = false
    )
    private static float qmkraft$neutralX(float x) {
        return 0f;
    }

    @ModifyVariable(
        method = "writeStick(FFZ)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 1,
        remap = false
    )
    private static float qmkraft$neutralY(float y) {
        return 0f;
    }

    @ModifyVariable(
        method = "writeStick(FFZ)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0,
        remap = false
    )
    private static boolean qmkraft$neutralSprint(boolean sprint) {
        return false;
    }
}
