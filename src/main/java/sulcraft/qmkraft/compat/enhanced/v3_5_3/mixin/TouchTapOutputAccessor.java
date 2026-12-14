package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.touch.TouchTap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = TouchTap.class, remap = false)
public interface TouchTapOutputAccessor {

    @Invoker("trigger")
    static boolean qmkraft$trigger(int axis) {
        throw new AssertionError();
    }

    @Accessor("USE")
    static int qmkraft$useAxis() {
        throw new AssertionError();
    }

    @Accessor("ATTACK")
    static int qmkraft$attackAxis() {
        throw new AssertionError();
    }
}
