package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.bindings.InputBindingImpl;
import dev.isxander.controlify.controller.input.InputComponent;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.touch.TouchPad;
import dev.isxander.controlify.utils.MinecraftUtil;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.compat.enhanced.v3_5_3.CustomBindingState;

@Mixin(value = InputBindingImpl.class, remap = false)
public abstract class BindingStateMixin {

    @Shadow @Final
    private InputComponent inputComponent;

    @Shadow
    private boolean suppressed;

    @ModifyArg(
        method = "pushState",
        at = @At(
            value = "INVOKE",
            target = "Ldev/isxander/controlify/utils/ResizableRingBuffer;push(Ljava/lang/Object;)V"
        ),
        index = 0
    )
    private Object sulbuttons$mergeState(Object original) {
        var binding = (InputBindingImpl) (Object) this;

        CustomBindingState.update(binding, false);

        if (sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWidgetRouting.enabled())
            return original;

        if (!WidgetRuntime.hudVisibility().hudEnabled())
            return original;

        if (inputComponent == null || suppressed)
            return original;

        if (!TouchPad.active())
            return original;

        if (MinecraftUtil.getScreen() != null)
            return original;

        var touchscreen = TouchPadAccessor.sulbuttons$entity();

        if (touchscreen == null)
            return original;

        if (inputComponent.getController() != touchscreen)
            return original;

        if (ControlifyApi.get().getCurrentController()
                .orElse(null) != touchscreen)
            return original;

        if (WidgetRuntime.registry()
                .sampleBinding(binding.id().toString())) {
            CustomBindingState.update(binding, true);
            return Math.max((Float) original, 1.0f);
        }

        return original;
    }
}
