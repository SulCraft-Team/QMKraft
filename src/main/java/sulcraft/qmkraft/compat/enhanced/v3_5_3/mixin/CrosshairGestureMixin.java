package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import sulcraft.qmkraft.compat.minecraft.v26_3.gesture.FoodEligibility;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sulcraft.qmkraft.core.gesture.GesturePolicy;
import sulcraft.qmkraft.core.gesture.MiningGesture;
import sulcraft.qmkraft.compat.minecraft.v26_3.gesture.HeldItemClassifier;
import sulcraft.qmkraft.core.settings.InputSettings;
import sulcraft.qmkraft.core.settings.InputSettings.Option;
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

    @Shadow
    @Final
    private static int ATTACK;

    @Shadow
    @Final
    private static int USE;

    @Unique
    private static GesturePolicy.Mode sul$gestureMode;

    @Unique
    private static InteractionHand sul$foodHand;

    @Unique
    private static boolean sul$foodHold;

    @Unique
    private static void sul$select(LocalPlayer player) {
        var selection = HeldItemClassifier.select(player);
        sul$gestureMode = selection.mode();
        sul$foodHand = selection.foodHand();
    }

    @Unique
    private static boolean sul$adaptiveEnabled() {
        return sul$enabled()
            && InputSettings.current().get(Option.ADAPTIVE);
    }

    @Inject(method = "land", at = @At("RETURN"))
    private static void sul$chooseGesture(CallbackInfo ci) {
        sul$gestureMode = null;
        sul$foodHand = null;
        sul$foodHold = false;

        if (!sul$adaptiveEnabled()) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;

        if (player != null) {
            sul$select(player);

            if (InputSettings.current().get(Option.TRACE)) {
                sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft] Gesture: " + sul$gestureMode
                    + " main=" + player.getMainHandItem()
                    + " off=" + player.getOffhandItem()
                );
            }
        }
    }

    @Inject(
        method = "holdUses",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void sul$adaptiveHold(
        ItemStack stack,
        LocalPlayer player,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (sul$adaptiveEnabled() && sul$gestureMode != null) {
            // Re-evaluate at the actual hold threshold, not just finger-down.
            sul$select(player);
            sul$foodHold = sul$foodHand != null;
            cir.setReturnValue(
                sul$gestureMode == GesturePolicy.Mode.HOLD_USE
            );
        }
    }

    @ModifyArg(
        method = "lifted",
        at = @At(
            value = "INVOKE",
            target = "Ldev/isxander/controlify/touch/TouchTap;press(IJFF)V"
        ),
        index = 0
    )
    private static int sul$adaptiveTap(int originalAxis) {
        if (sul$adaptiveEnabled()) {
            var mc = Minecraft.getInstance();

            var preference =
                sulcraft.qmkraft.compat.minecraft.v26_3
                    .gesture.TargetInteractionPolicy.tap(
                        mc.player, mc.hitResult
                    );

            switch (preference) {
                case USE:
                    return USE;

                case ATTACK:
                    return ATTACK;

                default:
                    break;
            }
        }


        if (sul$adaptiveEnabled()
                && sul$gestureMode == GesturePolicy.Mode.HOLD_USE
                && sul$foodHand == null) {
            return ATTACK;
        }
        // Food does not remap a tap: preserve Enhanced's native target action.

        return originalAxis;
    }

    @Inject(
        method = {"lifted", "look", "letGo"},
        at = @At("RETURN")
    )
    private static void sul$clearGesture(CallbackInfo ci) {
        sul$gestureMode = null;
        sul$foodHand = null;
        sul$foodHold = false;
        if (!sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeWorldGestureRuntime.live()) {
            MiningGesture.end();
        }
    }

    @Inject(method = "update", at = @At("RETURN"))
    private static void sul$observeMining(CallbackInfo ci) {
        if (sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeWorldGestureRuntime.live()) {
            return;
        }

        boolean mining = false;
        if (sul$enabled() && sul$phaseField != null && sul$fingerField != null) {
            try {
                mining = sul$fingerField.get(null) != null
                    && sul$phaseField.get(null) instanceof Enum<?> phase
                    && phase.name().equals("BREAK");
            } catch (IllegalAccessException ignored) { }
        }
        MiningGesture.update(mining);
    }

    @Inject(
        method = "trigger",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void qmkraft$routeNativeTrigger(
        int axis,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (axis != USE && axis != ATTACK)
            return;

        if (!sulcraft.qmkraft.core.WidgetRuntime
                .hudVisibility().gameplayEnabled()) {
            cir.setReturnValue(false);
            return;
        }

        if (sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeWorldGestureRuntime.live()) {
            cir.setReturnValue(false);
            return;
        }


        var mc = Minecraft.getInstance();

        if (mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive()) {

            sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeWorldActions.clear();

            cir.setReturnValue(false);
            return;
        }

        boolean down = cir.getReturnValue();

        if (axis == USE
                && down
                && sul$adaptiveEnabled()
                && sul$foodHold
                && sul$foodHand != null) {

            var player = mc.player;

            boolean ongoing =
                player.isUsingItem()
                && player.getUsedItemHand() == sul$foodHand
                && player.getUseItem().get(
                    net.minecraft.core.component.DataComponents.FOOD
                ) != null;

            if (!ongoing) {
                down = FoodEligibility.canUseFoodGesture(
                    player,
                    player.getItemInHand(sul$foodHand)
                );
            }
        }

        if (axis == ATTACK && MiningGesture.suspended()) {
            down = false;
        }

        sulcraft.qmkraft.compat.minecraft.v26_3
            .input.NativeWorldActions.setDown(
                axis == USE ? "key.use" : "key.attack",
                down
            );

        // Prevent duplicate virtual controller output.
        cir.setReturnValue(false);
    }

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
                || !InputSettings.current().get(Option.MINING_DRAG)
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
        return InputSettings.current().get(Option.CROSSHAIR)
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
        cir.setReturnValue(
            sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeTargeting.resolve(
                    player, camera, partialTicks, x, y,
                    sul$enabled()
                        ? sulcraft.qmkraft.compat.minecraft.v26_3
                            .input.NativeTargeting.Mode.CROSSHAIR
                        : sulcraft.qmkraft.compat.minecraft.v26_3
                            .input.NativeTargeting.Mode.DIRECT
                )
        );
    }

    @Inject(method = "press", at = @At("TAIL"))
    private static void qmkraft$nativeWorldTap(
        int axis, long now, float x, float y,
        CallbackInfo ci
    ) {
        if (sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeWorldGestureRuntime.live()) {
            return;
        }

        var mc = Minecraft.getInstance();

        if (mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive())
            return;

        if (!sulcraft.qmkraft.core.WidgetRuntime
                .hudVisibility().gameplayEnabled())
            return;

        String key = axis == USE
            ? "key.use"
            : axis == ATTACK ? "key.attack" : null;

        if (key != null) {
            sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeWorldActions.tap(key);
        }
    }

    @Inject(method = "letGo", at = @At("HEAD"))
    private static void qmkraft$clearNativeWorldActions(
        CallbackInfo ci
    ) {
        if (sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeWorldGestureRuntime.live()) {
            return;
        }

        sulcraft.qmkraft.compat.minecraft.v26_3
            .input.NativeWorldActions.clear();
    }
}
