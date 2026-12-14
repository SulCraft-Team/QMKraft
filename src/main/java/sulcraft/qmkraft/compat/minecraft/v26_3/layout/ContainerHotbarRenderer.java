package sulcraft.qmkraft.compat.minecraft.v26_3.layout;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class ContainerHotbarRenderer {

    private static final Identifier HOTBAR =
        Identifier.parse("minecraft:hud/hotbar");

    private static final Identifier SELECTION =
        Identifier.parse("minecraft:hud/hotbar_selection");

    private static final Identifier LEFT =
        Identifier.parse("minecraft:hud/hotbar_offhand_left");

    private static final Identifier RIGHT =
        Identifier.parse("minecraft:hud/hotbar_offhand_right");

    private ContainerHotbarRenderer() {}

    public static void render(GuiGraphicsExtractor graphics) {
        var mc = Minecraft.getInstance();

        if (mc.player == null || mc.player.isSpectator())
            return;

        int w = graphics.guiWidth();
        int h = graphics.guiHeight();

        int center = w / 2;

        var inventory = mc.player.getInventory();

        graphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            HOTBAR,
            center - 91, h - 22,
            182, 22
        );

        graphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            SELECTION,
            center - 92 + inventory.getSelectedSlot() * 20,
            h - 23,
            24, 23
        );

        for (int i = 0; i < 9; i++) {
            var stack = inventory.getItem(i);

            if (stack.isEmpty())
                continue;

            int x = center - 88 + i * 20;
            int y = h - 19;

            graphics.item(stack, x, y);
            graphics.itemDecorations(mc.font, stack, x, y);
        }

        boolean inventoryLeft =
            HotbarGeometry.inventoryOnLeft();

        var offhand = HotbarGeometry.offhand(w, h);

        if (offhand != null) {
            drawAccessory(
                graphics, offhand, !inventoryLeft
            );

            var stack = mc.player.getOffhandItem();

            if (!stack.isEmpty()) {
                int x = HotbarGeometry.itemCenterX(
                    offhand, !inventoryLeft
                ) - 8;

                int y = h - 19;

                graphics.item(stack, x, y);
                graphics.itemDecorations(
                    mc.font, stack, x, y
                );
            }
        }

    }


    private static void drawAccessory(
        GuiGraphicsExtractor graphics,
        HotbarGeometry.Bounds bounds,
        boolean left
    ) {
        graphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            left ? LEFT : RIGHT,
            bounds.x(), bounds.y(),
            bounds.width(), bounds.height()
        );
    }
}
