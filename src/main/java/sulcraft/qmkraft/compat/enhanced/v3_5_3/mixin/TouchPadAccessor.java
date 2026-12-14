package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.touch.TouchPad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = TouchPad.class, remap = false)
public interface TouchPadAccessor {
    @Invoker("mode")
    static dev.isxander.controlify.touch.TouchMode sulbuttons$mode() {
        throw new AssertionError();
    }

    @Invoker("entity")
    static ControllerEntity sulbuttons$entity() {
        throw new AssertionError();
    }

    @Invoker("hint")
    static void qmkraft$touchMouseHint(String value) {
        throw new AssertionError();
    }
}
