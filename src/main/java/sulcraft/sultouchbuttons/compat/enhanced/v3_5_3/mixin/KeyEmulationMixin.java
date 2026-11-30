package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.bindings.KeyMappingHandle;
import dev.isxander.controlify.bindings.output.KeyMappingEmulationOutput;
import dev.isxander.controlify.controller.ControllerEntity;

import net.minecraft.client.KeyMapping;

import java.util.function.BooleanSupplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.CustomBindingState;
import sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.CustomKeyCleanup;

@Mixin(value = KeyMappingEmulationOutput.class, remap = false)
public abstract class KeyEmulationMixin {

    @Unique
    private InputBinding sulbuttons$binding;

    @Unique
    private KeyMapping sulbuttons$key;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sulbuttons$captureBinding(
        ControllerEntity controller,
        InputBinding binding,
        KeyMapping keyMapping,
        BooleanSupplier toggleCondition,
        CallbackInfo ci
    ) {
        sulbuttons$binding = binding;
        sulbuttons$key = keyMapping;
    }

    @Redirect(
        method = "push",
        at = @At(
            value = "INVOKE",
            target = "Ldev/isxander/controlify/bindings/KeyMappingHandle;controlify$setPressed(Z)V"
        )
    )
    private void sulbuttons$trackKey(
        KeyMappingHandle handle,
        boolean pressed
    ) {
        handle.controlify$setPressed(pressed);

        if (pressed) {
            if (CustomBindingState.isActive(
                    sulbuttons$binding)) {
                CustomKeyCleanup.pressed(sulbuttons$key);
            }
        } else {
            CustomKeyCleanup.released(sulbuttons$key);
        }
    }
}
