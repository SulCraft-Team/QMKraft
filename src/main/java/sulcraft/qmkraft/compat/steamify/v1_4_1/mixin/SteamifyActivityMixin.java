package sulcraft.qmkraft.compat.steamify.v1_4_1.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.compat.steamify.v1_4_1.SteamifyActivity;

@Mixin(targets = "com.rousev.steamify.Steamify", remap = false)
public abstract class SteamifyActivityMixin {

    @Shadow
    private static boolean[] pressedNow;

    @Shadow
    private static boolean controllerWasActive;

    @Unique
    private boolean qmkraft$previouslyActive;

    @Inject(method = "readInputs", at = @At("RETURN"))
    private void qmkraft$freshButton(long now, CallbackInfo ci) {
        for (boolean pressed : pressedNow) {
            if (pressed) {
                SteamifyActivity.freshControllerInput();
                break;
            }
        }
    }

    @Inject(method = "followControllerActivity", at = @At("HEAD"))
    private void qmkraft$beforeActivity(
        float x, float y, CallbackInfo ci
    ) {
        qmkraft$previouslyActive = controllerWasActive;
    }

    @Inject(method = "followControllerActivity", at = @At("RETURN"))
    private void qmkraft$afterActivity(
        float x, float y, CallbackInfo ci
    ) {
        if (!qmkraft$previouslyActive && controllerWasActive)
            SteamifyActivity.freshControllerInput();
    }
}
