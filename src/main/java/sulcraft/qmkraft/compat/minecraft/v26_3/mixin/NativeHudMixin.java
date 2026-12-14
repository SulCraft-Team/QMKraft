package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.compat.minecraft.v26_3.layout.NativeHudRuntime;

@Mixin(Hud.class)
public abstract class NativeHudMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void qmkraft$renderHud(
        GuiGraphicsExtractor graphics,
        DeltaTracker deltaTracker,
        CallbackInfo ci
    ) {
        NativeHudRuntime.render(graphics);
    }
}
