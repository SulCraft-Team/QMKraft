package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.ingame.ControllerPlayerMovement;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.utils.MinecraftUtil;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sulcraft.qmkraft.compat.enhanced.v3_5_3.DirectSneak;

@Mixin(value = ControllerPlayerMovement.class, remap = false)
public abstract class DirectSneakMixin {
    @Shadow @Final
    private ControllerEntity controller;

    @Inject(method = "tick", at = @At("RETURN"))
    private void qmkraft$directSneak(CallbackInfo ci) {
        if (!DirectSneak.enabled()) return;
        if (MinecraftUtil.getScreen() != null) return;
        if (controller != TouchPadAccessor.sulbuttons$entity()) return;

        var input = (ClientInput) (Object) this;
        var old = input.keyPresses;

        input.keyPresses = new Input(
            old.forward(),
            old.backward(),
            old.left(),
            old.right(),
            old.jump(),
            DirectSneak.pressed(),
            old.sprint()
        );
    }
}
