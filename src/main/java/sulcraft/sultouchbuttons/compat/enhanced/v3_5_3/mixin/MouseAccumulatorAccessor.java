package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MouseHandler.class)
public interface MouseAccumulatorAccessor {

    @Accessor("accumulatedDX")
    void sulbuttons$setAccumulatedDX(double value);

    @Accessor("accumulatedDY")
    void sulbuttons$setAccumulatedDY(double value);
}
