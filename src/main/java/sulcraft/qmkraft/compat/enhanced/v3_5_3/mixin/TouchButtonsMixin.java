package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import dev.isxander.controlify.touch.TouchInput;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sulcraft.qmkraft.compat.enhanced.v3_5_3.TouchAdapter;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Unique;
import sulcraft.qmkraft.core.FingerIdentity;
import sulcraft.qmkraft.core.WidgetRuntime;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchButtons",
    remap = false
)
public abstract class TouchButtonsMixin {

    @Shadow
    static boolean held(int index, long now) {
        throw new AssertionError();
    }

    @org.spongepowered.asm.mixin.injection.Redirect(
        method = "buttonMask",
        at = @At(
            value = "INVOKE",
            target = "Ldev/isxander/controlify/touch/TouchButtons;held(IJ)Z"
        )
    )
    private static boolean qmkraft$directSneakMask(int index, long now) {
        if ("sneak".equals(qmkraft$nativeId(index))) {
            return false;
        }
        return held(index, now);
    }

    @Shadow @Final static List<?> BUTTONS;
    @Shadow @Final private static Map<?, ?> CLAIMS;

    @Unique
    private static String qmkraft$nativeId(int index) {
        if (index < 0 || index >= BUTTONS.size()) return null;
        return ((NativeButtonAccessor) BUTTONS.get(index)).sulbuttons$name();
    }

    @Unique
    private static void qmkraft$publishClaims() {
        Set<FingerIdentity> identities = new HashSet<>();

        CLAIMS.forEach((key, claim) -> {
            var finger = (FingerKeyAccessor) key;

            identities.add(
                new FingerIdentity(
                    finger.sulbuttons$touchId(),
                    finger.sulbuttons$fingerId()
                )
            );
        });

        sulcraft.qmkraft.compat.minecraft.v26_3
            .input.TouchOwnership.legacyClaims(identities);
    }

    @Inject(method = "update", at = @At("RETURN"))
    private static void qmkraft$nativeUpdate(
        List<TouchInput.Finger> fingers, @Coerce Object view,
        CallbackInfoReturnable<float[]> cir
    ) {
        qmkraft$publishClaims();

        var gestures = WidgetRuntime.nativeGestures();
        if (gestures.empty()) return;
        Map<String, Set<FingerIdentity>> down = new HashMap<>();
        CLAIMS.forEach((key, claim) -> {
            String id = qmkraft$nativeId(((NativeClaimAccessor) claim).qmkraft$buttonIndex());
            if (id == null || !gestures.supports(id)) return;
            var finger = (FingerKeyAccessor) key;
            down.computeIfAbsent(id, k -> new HashSet<>()).add(
                new FingerIdentity(finger.sulbuttons$touchId(), finger.sulbuttons$fingerId()));
        });
        // NativeButtonRuntime now owns gesture sampling.
    }

    @Inject(method = "held", at = @At("RETURN"), cancellable = true)
    private static void qmkraft$nativeLock(int index, long now,
            CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) return;
        String id = qmkraft$nativeId(index);
        if (id != null && WidgetRuntime.nativeGestures().locked(id)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
        method = "claim",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void qmkraft$reserveSneak(
        TouchInput.Finger finger,
        @Coerce Object view,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (sulcraft.qmkraft.compat.minecraft.v26_3
                .input.NativeButtonRuntime.reservesSneak(
                    finger.startX(),
                    finger.startY()
                )) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "claim", at = @At("RETURN"),
            cancellable = true)
    private static void sulbuttons$claim(
        TouchInput.Finger finger,
        @Coerce Object view,
        CallbackInfoReturnable<Boolean> cir
    ) {
        qmkraft$publishClaims();

        if (!cir.getReturnValue() && TouchAdapter.claim(finger)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "owns", at = @At("RETURN"),
            cancellable = true)
    private static void sulbuttons$owns(
        @Coerce Object key,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (cir.getReturnValue()) return;

        FingerKeyAccessor access = (FingerKeyAccessor) key;

        // Native sneak contacts must never become world taps.
        for (var finger : TouchInput.fingers()) {
            if (finger.touchId() == access.sulbuttons$touchId()
                    && finger.fingerId() == access.sulbuttons$fingerId()
                    && sulcraft.qmkraft.compat.minecraft.v26_3
                        .input.NativeButtonRuntime.reservesSneak(
                            finger.startX(),
                            finger.startY()
                        )) {
                cir.setReturnValue(true);
                return;
            }
        }

        if (TouchAdapter.owns(
                access.sulbuttons$touchId(),
                access.sulbuttons$fingerId())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "update", at = @At("HEAD"))
    private static void sulbuttons$update(
        List<TouchInput.Finger> fingers,
        @Coerce Object view,
        CallbackInfoReturnable<float[]> cir
    ) {
        TouchAdapter.update(fingers);
    }

    @Inject(method = "letGo", at = @At("HEAD"))
    private static void sulbuttons$clear(CallbackInfo ci) {
        sulcraft.qmkraft.compat.minecraft.v26_3
            .input.TouchOwnership.clearLegacyClaims();

        TouchAdapter.clear();
        WidgetRuntime.nativeGestures().clear();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private static void sulbuttons$render(
        GuiGraphicsExtractor graphics,
        @Coerce Object view,
        boolean placedOnly,
        CallbackInfo ci
    ) {
        if (!placedOnly) TouchAdapter.render(graphics);
    }
}
