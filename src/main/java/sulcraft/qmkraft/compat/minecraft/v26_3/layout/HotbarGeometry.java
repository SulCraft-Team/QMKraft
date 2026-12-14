package sulcraft.qmkraft.compat.minecraft.v26_3.layout;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;

public final class HotbarGeometry {

    private HotbarGeometry() {}

    private static volatile java.util.function.BooleanSupplier
        touchVisibility = () -> false;

    public static void setTouchVisibility(
        java.util.function.BooleanSupplier visibility
    ) {
        touchVisibility = visibility;
    }

    public static boolean accessoriesVisible() {
        var mc = Minecraft.getInstance();

        return mc.player != null
            && mc.gui.screen() == null
            && !mc.player.isSpectator()
            && !mc.gui.hud.isHidden()
            && sulcraft.qmkraft.core.WidgetRuntime.hudVisibility().gameplayEnabled()
            && NativeHudRuntime.active();
    }


    public record Bounds(int x, int y, int width, int height) {

        public boolean contains(float px, float py) {
            return px >= x && px < x + width
                && py >= y && py < y + height;
        }
    }

    public static boolean inventoryOnLeft() {
        var mc = Minecraft.getInstance();

        return mc.player != null
            && mc.player.getMainArm() == HumanoidArm.LEFT;
    }

    private static Bounds accessory(
        int width, int height,
        boolean left, int extra
    ) {
        int x = left
            ? width / 2 - 120 - extra
            : width / 2 + 91 + extra;

        if (x < 0 || x + 29 > width)
            return null;

        return new Bounds(x, height - 23, 29, 24);
    }

    public static Bounds offhand(int width, int height) {
        return accessory(
            width, height,
            !inventoryOnLeft(), 0
        );
    }

    public static Bounds inventory(int width, int height) {
        var mc = Minecraft.getInstance();

        boolean attackIndicator =
            "HOTBAR".equals(
                mc.options.attackIndicator().get().name()
            );

        return accessory(
            width, height,
            inventoryOnLeft(),
            attackIndicator ? 29 : 0
        );
    }

    public static int itemCenterX(
        Bounds bounds, boolean left
    ) {
        return bounds.x() + (left ? 11 : 18);
    }
}
