package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "dev.isxander.controlify.touch.TouchButtons$Claim", remap = false)
public interface NativeClaimAccessor {
    @Accessor("button") int qmkraft$buttonIndex();
}
