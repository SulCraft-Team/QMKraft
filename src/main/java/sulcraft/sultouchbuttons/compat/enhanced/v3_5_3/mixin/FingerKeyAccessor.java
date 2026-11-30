package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchPad$FingerKey",
    remap = false
)
public interface FingerKeyAccessor {
    @Accessor("touchId")
    long sulbuttons$touchId();

    @Accessor("fingerId")
    long sulbuttons$fingerId();
}
