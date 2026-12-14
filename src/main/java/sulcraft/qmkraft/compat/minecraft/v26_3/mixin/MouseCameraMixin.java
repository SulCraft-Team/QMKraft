package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import sulcraft.qmkraft.core.input.TouchRuntime;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.core.FingerIdentity;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.input.CameraTracker;
import sulcraft.qmkraft.compat.minecraft.v26_3.input.CameraBoundary;


@Mixin(MouseHandler.class)
public abstract class MouseCameraMixin {

    @Unique
    private final CameraTracker qmkraft$camera =
        new CameraTracker();

    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    @Unique
    private long qmkraft$observedScreenEpoch;

    @Unique
    private long qmkraft$lastLog;

    @Inject(
        method = "handleAccumulatedMovement",
        at = @At("HEAD")
    )
    private void qmkraft$resetCameraBoundary(CallbackInfo ci) {
        if (sulcraft.qmkraft.compat.minecraft.v26_3
                .osk.KeyboardOverlay.captured()
                && Minecraft.getInstance().gui.screen() == null) {
            accumulatedDX = 0;
            accumulatedDY = 0;
            qmkraft$camera.clear();
        }

        if (qmkraft$observedScreenEpoch == CameraBoundary.epoch())
            return;

        qmkraft$observedScreenEpoch = CameraBoundary.epoch();
        qmkraft$camera.clear();

        // Discard movement accumulated in the previous screen,
        // even when the closing finger has already lifted.
        accumulatedDX = 0;
        accumulatedDY = 0;
    }

    @Inject(
        method = "handleAccumulatedMovement",
        at = @At("TAIL")
    )
    private void qmkraft$cameraFrame(CallbackInfo ci) {
        sulcraft.qmkraft.compat.minecraft.v26_3
            .input.NativeWorldGestureRuntime.update();

        var mc = Minecraft.getInstance();

        if (!sulcraft.qmkraft.core.WidgetRuntime.hudVisibility().gameplayEnabled() ||
            mc.player == null ||
            mc.gui.screen() != null ||
            !mc.isWindowActive()) {

            qmkraft$camera.clear();
            return;
        }

        var turn = qmkraft$camera.update(
            TouchRuntime.tracker().snapshot(),

            finger -> {
                if (!sulcraft.qmkraft.compat.minecraft.v26_3
                        .input.NativeWorldGestureRuntime
                        .allowsCamera(finger)) {
                    return false;
                }

                if (sulcraft.qmkraft.compat.minecraft.v26_3
                        .input.NativeWorldGestureRuntime
                        .blockedByScreen(finger))
                    return false;

                // Keep an existing camera contact until lift.
                if (qmkraft$camera.owns(finger))
                    return true;

                return !sulcraft.qmkraft.compat.minecraft.v26_3
                    .input.TouchOwnership.reserved(finger);
            }
        );

        if (turn.x() == 0 && turn.y() == 0)
            return;

        var window = mc.getWindow();

        float aspect =
            (float) window.getGuiScaledWidth()
            / Math.max(1, window.getGuiScaledHeight());

        double units = 360.0 / 0.15;

        mc.player.turn(
            turn.x() * units,
            turn.y() * units / aspect
        );

        long now = System.nanoTime();

        if (sulcraft.qmkraft.core.diagnostics.Diagnostics.movementTraceEnabled()
                && now - qmkraft$lastLog >= 150_000_000L) {

            sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT,
    String.format(java.util.Locale.ROOT,
                "[QMKraft/Camera] dx=%.5f dy=%.5f",
                turn.x(), turn.y())
);

            qmkraft$lastLog = now;
        }
    }
}
