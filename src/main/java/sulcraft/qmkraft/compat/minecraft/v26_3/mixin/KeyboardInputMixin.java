package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import sulcraft.qmkraft.core.input.TouchRuntime;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.entity.player.Input;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.core.input.JoystickTracker;


@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {



    @Unique
    private long qmkraft$lastLog;

    @Unique
    private boolean qmkraft$wasHeld;

    @Unique
    private final sulcraft.qmkraft.core.input.BoatSteering
        qmkraft$boatSteering =
            new sulcraft.qmkraft.core.input.BoatSteering();

    @Unique
    private Object qmkraft$boatVehicle;

    @Inject(method = "tick", at = @At("HEAD"))
    private void qmkraft$sampleNativeButtons(CallbackInfo ci) {
        sulcraft.qmkraft.compat.minecraft.v26_3.input
            .NativeButtonRuntime.update();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void qmkraft$sampleJoystick(CallbackInfo ci) {
        var mc = Minecraft.getInstance();

        if (sulcraft.qmkraft.core.diagnostics.Diagnostics.movementTraceEnabled()
                && mc.player != null && mc.gui.screen() == null) {
            var keys = this.keyPresses;

            boolean space = mc.options.keyJump.isDown();

            boolean rawSpace =
                ((KeyMappingAccessor) (Object)
                    mc.options.keyJump).qmkraft$getRawDown();

            boolean touchSpace =
                sulcraft.qmkraft.compat.minecraft.v26_3
                    .input.NativeHeldKeys.isDown("key.jump");

            if (space || rawSpace || touchSpace) {
                sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT,
    String.format(java.util.Locale.ROOT, "[QMKraft/JumpSources] raw=%b touch=%b effective=%b focused=%b",
                    rawSpace, touchSpace, space,
                    mc.isWindowActive())
);
            }

            boolean forward = mc.options.keyUp.isDown();

            if (space || forward || keys.jump() || keys.forward()) {
                sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT,
    String.format(java.util.Locale.ROOT, "[QMKraft/Keyboard] jumpKey=%b forwardKey=%b jumpInput=%b forwardInput=%b implementation=%s",
                    space,
                    forward,
                    keys.jump(),
                    keys.forward(),
                    mc.player.input.getClass().getName())
);
            }
        }


        if (!sulcraft.qmkraft.core.WidgetRuntime.hudVisibility().gameplayEnabled()
                || mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive()) {
            sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeJoystickRuntime.STICK.clear();
            qmkraft$wasHeld = false;
            qmkraft$boatSteering.reset();
            qmkraft$boatVehicle = null;
            return;
        }

        var window = mc.getWindow();

        var state = sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeJoystickRuntime.STICK.update(
            TouchRuntime.tracker().snapshot().stream()
                .filter(f ->
                    !sulcraft.qmkraft.compat.minecraft.v26_3.input
                        .NativeWorldGestureRuntime.blockedByScreen(f)
                    && !sulcraft.qmkraft.compat.minecraft.v26_3.input
                        .NativeWidgetRouting.owns(f))
                .toList(),
            window.getGuiScaledWidth(),
            window.getGuiScaledHeight()
        );

        boolean held = sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeJoystickRuntime.STICK.ownsFinger();

        var vehicle = mc.player.getControlledVehicle();

        boolean boat = vehicle instanceof
            net.minecraft.world.entity.vehicle.boat.AbstractBoat;

        if (!held || !boat || vehicle != qmkraft$boatVehicle) {
            qmkraft$boatSteering.reset();
        }

        qmkraft$boatVehicle =
            held && boat ? vehicle : null;

        if (held) {
            var previous = this.keyPresses;

            // Convert touchscreen coordinates to Minecraft axes.
            float left = -state.x();
            float forward = -state.y();

            if (boat) {
                left = qmkraft$boatSteering.filter(
                    left, forward
                );
            }

            this.moveVector = new Vec2(left, forward);

            this.keyPresses = new Input(
                forward > 0.001f,
                forward < -0.001f,
                left > 0.001f,
                left < -0.001f,
                previous.jump(),
                previous.shift(),
                previous.sprint() || state.sprint()
            );
        }

        long now = System.nanoTime();

        if (sulcraft.qmkraft.core.diagnostics.Diagnostics.movementTraceEnabled()
                && (held != qmkraft$wasHeld ||
            (held && now - qmkraft$lastLog >= 200_000_000L))) {

            sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT,
    String.format(java.util.Locale.ROOT,
                "[QMKraft/Joystick] held=%b x=%.3f y=%.3f magnitude=%.3f sprint=%b",
                held,
                state.x(),
                state.y(),
                state.magnitude(),
                state.sprint())
);

            qmkraft$lastLog = now;
        }

        qmkraft$wasHeld = held;
    }
}
