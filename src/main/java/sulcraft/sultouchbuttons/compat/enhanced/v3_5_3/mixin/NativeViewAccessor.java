package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchPad$View",
    remap = false
)
public interface NativeViewAccessor {
    @Accessor("width")
    int sulbuttons$width();

    @Accessor("height")
    int sulbuttons$height();
}
