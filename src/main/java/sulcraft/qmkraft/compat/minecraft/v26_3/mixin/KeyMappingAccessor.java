package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {

    @Accessor("isDown")
    boolean qmkraft$getRawDown();

    @Accessor("clickCount")
    int qmkraft$getClickCount();

    @Accessor("clickCount")
    void qmkraft$setClickCount(int count);
}
