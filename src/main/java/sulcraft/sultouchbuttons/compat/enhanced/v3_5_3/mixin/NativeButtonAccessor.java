package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchButtons$Button",
    remap = false
)
public interface NativeButtonAccessor {
    @Accessor("name")
    String sulbuttons$name();
}
