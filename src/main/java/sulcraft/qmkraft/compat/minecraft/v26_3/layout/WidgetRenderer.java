package sulcraft.qmkraft.compat.minecraft.v26_3.layout;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import sulcraft.qmkraft.core.*;

public final class WidgetRenderer {

    private WidgetRenderer() {}

    private static int withOpacity(int argb, float opacity) {
        int alpha = Math.round((argb >>> 24) * opacity);
        return (argb & 0x00FFFFFF) | (alpha << 24);
    }

    private static void drawAccessory(
        GuiGraphicsExtractor graphics,
        HotbarGeometry.Bounds bounds,
        boolean left
    ) {
        graphics.blitSprite(
            net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
            net.minecraft.resources.Identifier.parse(
                left
                    ? "minecraft:hud/hotbar_offhand_left"
                    : "minecraft:hud/hotbar_offhand_right"
            ),
            bounds.x(),
            bounds.y(),
            bounds.width(),
            bounds.height()
        );
    }

    public static void render(GuiGraphicsExtractor graphics) {
        var mc = Minecraft.getInstance();
        if (mc.player == null) return;

        JoystickRenderer.render(graphics);
        sulcraft.qmkraft.compat.minecraft.v26_3
            .input.NativeMenuButtons.render(graphics);


        var window = mc.getWindow();
        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        if (mc.gui.screen() == null) {
            var bounds =
                sulcraft.qmkraft.compat.minecraft.v26_3
                    .input.NativeButtonRuntime.jumpBounds(w, h);

            if (bounds != null) {
                int x = bounds.x();
                int y = bounds.y();
                int side = bounds.side();

                boolean held =
                    sulcraft.qmkraft.compat.minecraft.v26_3
                        .input.NativeHeldKeys.isDown("key.jump");

                graphics.fill(
                    x, y, x + side, y + side,
                    0x80AAAAAA
                );

                graphics.fill(
                    x + 1, y + 1,
                    x + side - 1, y + side - 1,
                    held ? 0xC0808080 : 0x70202020
                );

                // QMKraft's own simple upward chevron.
                int cx = x + side / 2;
                int cy = y + side / 2;
                int arm = Math.max(3, side / 5);
                int thickness = Math.max(1, side / 14);

                for (int i = 0; i <= arm; i++) {
                    int py = cy - arm / 2 + i;

                    graphics.fill(
                        cx - i - thickness, py,
                        cx - i, py + thickness,
                        0xEFFFFFFF
                    );

                    graphics.fill(
                        cx + i, py,
                        cx + i + thickness, py + thickness,
                        0xEFFFFFFF
                    );
                }
            }
        }

        if (mc.gui.screen() == null) {
            var bounds =
                sulcraft.qmkraft.compat.minecraft.v26_3
                    .input.NativeButtonRuntime.sneakBounds(w, h);

            if (bounds != null) {
                int x = bounds.x();
                int y = bounds.y();
                int side = bounds.side();

                boolean held =
                    sulcraft.qmkraft.compat.minecraft.v26_3
                        .input.NativeHeldKeys.isDown("key.sneak");

                graphics.fill(
                    x, y, x + side, y + side,
                    0x80AAAAAA
                );

                graphics.fill(
                    x + 1, y + 1,
                    x + side - 1, y + side - 1,
                    held ? 0xC0808080 : 0x70202020
                );

                int cx = x + side / 2;
                int cy = y + side / 2;

                int arm = Math.max(3, side / 5);
                int thickness = Math.max(1, side / 14);

                for (int i = 0; i <= arm; i++) {
                    int py = cy + arm / 2 - i;

                    graphics.fill(
                        cx - i - thickness, py,
                        cx - i, py + thickness,
                        0xEFFFFFFF
                    );

                    graphics.fill(
                        cx + i, py,
                        cx + i + thickness, py + thickness,
                        0xEFFFFFFF
                    );
                }
            }
        }

        // Native accessory slots using Minecraft's own sprites.
        if (mc.gui.screen() == null
                && !mc.player.isSpectator()
                && !mc.gui.hud.isHidden()) {

            boolean inventoryLeft =
                HotbarGeometry.inventoryOnLeft();

            var inventory = HotbarGeometry.inventory(w, h);
            var offhand = HotbarGeometry.offhand(w, h);

            // Vanilla already draws occupied offhand slots.
            // We only supply the missing empty background.
            if (offhand != null
                    && mc.player.getOffhandItem().isEmpty()) {

                drawAccessory(
                    graphics, offhand, !inventoryLeft
                );
            }

            if (inventory != null) {
                drawAccessory(
                    graphics, inventory, inventoryLeft
                );

                int cx = HotbarGeometry.itemCenterX(
                    inventory, inventoryLeft
                );

                int cy = h - 11;

                // Three dots, centred in the actual item area.
                for (int i = -1; i <= 1; i++) {
                    int x = cx + i * 5 - 1;

                    graphics.fill(
                        x + 1, cy,
                        x + 3, cy + 2,
                        0x90000000
                    );

                    graphics.fill(
                        x, cy - 1,
                        x + 2, cy + 1,
                        0xFFFFFFFF
                    );
                }
            }
        }

        var widgets = WidgetRuntime.registry().widgets();
        var geometry = WidgetLayout.resolve(widgets, w, h);

        for (var widget : widgets) {
            var availability =
                sulcraft.qmkraft.core.input.WidgetAvailability
                    .resolve(widget);

            if (availability ==
                sulcraft.qmkraft.core.input.WidgetAvailability.State.HIDDEN)
                continue;

            boolean available =
                availability ==
                sulcraft.qmkraft.core.input.WidgetAvailability.State.AVAILABLE;

            var externalState = widget.state() == null
                ? null
                : WidgetRuntime.states().read(widget.state());

            boolean active = available && (
                externalState == null
                    ? WidgetRuntime.isActive(widget)
                    : externalState ==
                        sulcraft.qmkraft.core.state.FeatureState.ACTIVE
            );

            boolean pressed =
                WidgetRuntime.registry().isPressed(widget.id());

            boolean pulsing =
                WidgetRuntime.registry().isPulsing(widget.id());

            var visual = widget.style().resolve(
                widget.label(),
                widget.opacity(),
                available,
                active,
                pressed,
                pulsing
            );

            boolean opacityButton =
                widget.isProviderAction()
                && widget.action().equals(
                    sulcraft.qmkraft.core.appearance.OpacityOverride.ACTION
                );

            boolean forceOpaque = available && (
                opacityButton
                || (WidgetRuntime.opacityOverride()
                    && !widget.label().isBlank())
            );

            float opacity = forceOpaque
                ? 1.0f : visual.opacity();

            if (opacity <= 0.0f) continue;

            var bounds = geometry.get(widget.id());

            int x = bounds.x();
            int y = bounds.y();

            graphics.fill(
                x, y,
                x + bounds.width(),
                y + bounds.height(),
                withOpacity(
                    forceOpaque ? 0xFFAAAAAA : 0xC0AAAAAA,
                    opacity
                )
            );

            graphics.fill(
                x + 1, y + 1,
                x + bounds.width() - 1,
                y + bounds.height() - 1,
                withOpacity(
                    forceOpaque
                        ? (visual.highlighted()
                            ? 0xFF808080 : 0xFF202020)
                        : (visual.highlighted()
                            ? 0xC0808080 : 0xA0202020),
                    opacity
                )
            );

            String label = visual.label();

            if (WidgetLayout.isFlowWidget(widget)) {
                int limit = Math.max(0, bounds.width() - 8);

                if (mc.font.width(label) > limit) {
                    label = WidgetLayout.fitLabel(label, limit);
                }
            }

            graphics.centeredText(
                mc.font, label,
                bounds.centerX(),
                bounds.centerY() - 4,
                withOpacity(0xFFFFFFFF, opacity)
            );
        }
    }
}
