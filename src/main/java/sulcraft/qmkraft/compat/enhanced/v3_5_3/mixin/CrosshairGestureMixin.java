package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.touch.TouchPad;
import dev.isxander.controlify.touch.TouchTap;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TouchTap.class, remap = false)
public abstract class CrosshairGestureMixin {

    @org.spongepowered.asm.mixin.Shadow
    private static float fingerX;

    @org.spongepowered.asm.mixin.Shadow
    private static float fingerY;

    @org.spongepowered.asm.mixin.Shadow
    private static float lastX;

    @org.spongepowered.asm.mixin.Shadow
    private static float lastY;

    @org.spongepowered.asm.mixin.Unique
    private static final java.lang.reflect.Field sul$phaseField =
        sul$findField("phase");

    @org.spongepowered.asm.mixin.Unique
    private static final java.lang.reflect.Field sul$fingerField =
        sul$findField("finger");

    @org.spongepowered.asm.mixin.Unique
    private static java.lang.reflect.Field sul$findField(String name) {
        try {
            var field = TouchTap.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    @Inject(
        method = "drag",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void sul$miningDrag(
        CallbackInfoReturnable<float[]> cir
    ) {
        if (!sul$enabled()
                || cir.getReturnValue() != null
                || sul$phaseField == null
                || sul$fingerField == null) {
            return;
        }

        try {
            if (sul$fingerField.get(null) == null
                    || !(sul$phaseField.get(null) instanceof Enum<?> phase)
                    || !phase.name().equals("BREAK")) {
                return;
            }
        } catch (IllegalAccessException e) {
            return;
        }

        float dx = fingerX - lastX;
        float dy = fingerY - lastY;

        if (dx != 0f || dy != 0f) {
            cir.setReturnValue(new float[] {dx, dy});
        }
    }

    private static boolean sul$enabled() {
        return (Boolean.getBoolean("qmkraft.crosshairGestures") || Boolean.getBoolean("sultouch.crosshairGestures"))
            && TouchPad.tapMode();
    }

    @Inject(
        method = "pick(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/world/phys/HitResult;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void sul$vanillaPick(
        LocalPlayer player, Entity camera, float partialTicks,
        CallbackInfoReturnable<HitResult> cir
    ) {
        if (sul$enabled()) {
            cir.setReturnValue(null);
        }
    }

    @Inject(
        method = "pickAt",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void sul$crosshairTarget(
        LocalPlayer player, Entity camera,
        float partialTicks, float x, float y,
        CallbackInfoReturnable<HitResult> cir
    ) {
        if (sul$enabled()) {
            cir.setReturnValue(
                player.raycastHitResult(partialTicks, camera)
            );
        }
    }
}
