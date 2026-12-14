package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.joml.Vector3fc;

/**
 * QMKraft target selection.
 *
 * Independent of touch gestures and controller backends.
 */
public final class NativeTargeting {

    public enum Mode {
        CROSSHAIR,
        DIRECT
    }

    private NativeTargeting() {}

    public static HitResult resolve(
        LocalPlayer player,
        Entity cameraEntity,
        float partialTick,
        float x,
        float y,
        Mode mode
    ) {
        if (mode == Mode.CROSSHAIR) {
            return player.raycastHitResult(
                partialTick, cameraEntity
            );
        }

        return direct(
            player, cameraEntity,
            partialTick, x, y
        );
    }

    private static Vec3 vector(Vector3fc value) {
        return new Vec3(
            value.x(), value.y(), value.z()
        );
    }

    public static Vec3 screenRay(
        Vec3 forward,
        Vec3 left,
        Vec3 up,
        double fov,
        double aspect,
        float x,
        float y
    ) {
        double scale = Math.tan(
            Math.toRadians(fov) * 0.5
        );

        double horizontal = (0.5 - x)
            * 2.0 * scale * aspect;

        double vertical = (0.5 - y)
            * 2.0 * scale;

        return forward
            .add(left.scale(horizontal))
            .add(up.scale(vertical))
            .normalize();
    }

    public static HitResult direct(
        LocalPlayer player,
        Entity cameraEntity,
        float partialTick,
        float x,
        float y
    ) {
        var mc = Minecraft.getInstance();

        var camera = mc.gameRenderer.mainCamera();
        var window = mc.getWindow();

        Vec3 eye = cameraEntity.getEyePosition(
            partialTick
        );

        Vec3 origin =
            mc.options.getCameraType().isFirstPerson()
                ? eye : camera.position();

        Vec3 direction = screenRay(
            vector(camera.forwardVector()),
            vector(camera.leftVector()),
            vector(camera.upVector()),
            camera.getFov(),
            (double) window.getWidth()
                / Math.max(1, window.getHeight()),
            x, y
        );

        double blockRange =
            player.blockInteractionRange();

        double entityRange =
            player.entityInteractionRange();

        double length =
            Math.max(blockRange, entityRange)
                + origin.distanceTo(eye);

        Vec3 end = origin.add(
            direction.scale(length)
        );

        // Find the first visible block.
        var block = cameraEntity.level().clip(
            new ClipContext(
                origin,
                end,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                cameraEntity
            )
        );

        Vec3 visibleEnd =
            block.getType() == HitResult.Type.MISS
                ? end : block.getLocation();

        // Entities behind the first block are excluded.
        var entity = ProjectileUtil.getEntityHitResult(
            cameraEntity,
            origin,
            visibleEnd,
            new AABB(origin, visibleEnd).inflate(1.0),
            EntitySelector.CAN_BE_PICKED,
            origin.distanceToSqr(visibleEnd)
        );

        if (entity != null) {
            return validateReach(
                entity, eye, entityRange, direction
            );
        }

        return validateReach(
            block, eye, blockRange, direction
        );
    }

    private static HitResult validateReach(
        HitResult hit,
        Vec3 eye,
        double range,
        Vec3 direction
    ) {
        if (hit.getLocation().distanceToSqr(eye)
                <= range * range) {
            return hit;
        }

        Vec3 point = hit.getLocation();

        return BlockHitResult.miss(
            point,
            Direction.getApproximateNearest(
                direction.x,
                direction.y,
                direction.z
            ),
            BlockPos.containing(point)
        );
    }
}
