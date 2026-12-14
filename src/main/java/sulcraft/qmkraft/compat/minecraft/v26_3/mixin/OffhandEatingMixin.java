package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sulcraft.qmkraft.compat.minecraft.v26_3.gesture.OffhandEating;

@Mixin(Minecraft.class)
public abstract class OffhandEatingMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void qmkraft$eatTick(CallbackInfo ci) {
        OffhandEating.tick((Minecraft)(Object)this);
    }

    @Redirect(method = "handleKeybinds", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;releaseUsingItem(Lnet/minecraft/world/entity/player/Player;)V"))
    private void qmkraft$retainOffhandUse(MultiPlayerGameMode mode, Player player) {
        if (!OffhandEating.retainUse((Minecraft)(Object)this)) mode.releaseUsingItem(player);
    }
}
