package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeHeldKeys;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchPad",
    remap = false
)
public abstract class TouchJumpOutputMixin {

    // SDL3 gamepad SOUTH button (A).
    private static final int QMKRAFT_JUMP = 1;

    @ModifyVariable(
        method = "writeButtons(I)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0,
        remap = false
    )
    private static int qmkraft$transferJump(int mask) {
        return mask & ~QMKRAFT_JUMP;
    }
}
