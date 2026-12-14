package sulcraft.qmkraft.compat.minecraft.v26_3.layout;

import java.util.ArrayList;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import sulcraft.qmkraft.core.layout.AdaptivePlacement;
import sulcraft.qmkraft.core.layout.AdaptivePlacement.Rect;
import sulcraft.qmkraft.compat.minecraft.v26_3.mixin.ContainerGeometryAccessor;
import sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay;

public final class ContainerCloseButton {

    private static CloseScreenProvider provider;

    public static void registerProvider(CloseScreenProvider next) {
        provider = next;
    }

    public static Rect exclusion(Screen screen) {
        return owner == screen ? bounds : null;
    }

    private static Screen owner;
    private static Rect bounds;
    private static Screen pressedScreen;
    private static Rect pressedBounds;
    private static int previousWidth;
    private static int previousHeight;

    private ContainerCloseButton() {}

    public static void screenBoundary() {
        owner = null;
        bounds = null;

        // Preserve outstanding press ownership until release.
    }

    private static void reserve(
            ArrayList<Rect> occupied,
            HotbarGeometry.Bounds b) {

        if (b != null)
            occupied.add(new Rect(
                b.x(), b.y(), b.width(), b.height()
            ));
    }

    public static void render(
            GuiGraphicsExtractor graphics,
            Screen screen) {

        var mc = Minecraft.getInstance();

        if (screen != mc.gui.screen()
                || mc.player == null
                || mc.player.isSpectator()
                || !screen.shouldCloseOnEsc()) {
            screenBoundary();
            return;
        }

        int w = graphics.guiWidth();
        int h = graphics.guiHeight();

        if (owner != screen
                || previousWidth != w
                || previousHeight != h) {

            bounds = null;
            owner = screen;
            previousWidth = w;
            previousHeight = h;
        }

        Rect container;

        if (screen instanceof AbstractContainerScreen<?>) {
            var geometry = (ContainerGeometryAccessor) screen;

            container = new Rect(
                geometry.qmkraft$left(),
                geometry.qmkraft$top(),
                geometry.qmkraft$width(),
                geometry.qmkraft$height()
            );
        } else {
            container = provider == null
                ? null : provider.geometry(screen);
        }

        if (container == null) {
            screenBoundary();
            return;
        }

        var occupied = new ArrayList<Rect>();

        occupied.add(container);

        for (var child : screen.children()) {
            if (child instanceof AbstractWidget widget
                    && widget.visible) {

                occupied.add(new Rect(
                    widget.getX(), widget.getY(),
                    widget.getWidth(), widget.getHeight()
                ));
            }
        }

        // Reserve mirrored hotbar and offhand.
        occupied.add(new Rect(
            w / 2 - 92, h - 24, 184, 24
        ));

        reserve(occupied, HotbarGeometry.offhand(w, h));

        // Reserve the visible keyboard panel.
        if (KeyboardOverlay.covers(w / 2.0, h - 2)) {
            int top = h - 1;

            while (top > 0
                    && KeyboardOverlay.covers(
                        w / 2.0, top - 1))
                top--;

            occupied.add(new Rect(0, top, w, h - top));
        }

        int side = 20;

        Rect preferred = new Rect(
            container.right() + 4,
            container.y(),
            side, side
        );

        bounds = AdaptivePlacement.place(
            preferred,
            bounds,
            new Rect(2, 2, w - 4, h - 4),
            occupied,
            3
        );

        if (bounds == null)
            return;

        graphics.nextStratum();

        int x = bounds.x();
        int y = bounds.y();

        boolean pressed = pressedScreen == screen
            && bounds.equals(pressedBounds);

        graphics.fill(
            x, y, bounds.right(), bounds.bottom(),
            0xFFA0A0A0
        );

        graphics.fill(
            x + 1, y + 1,
            bounds.right() - 1, bounds.bottom() - 1,
            pressed ? 0xFF777D87 : 0xD0202020
        );

        graphics.text(
            mc.font, "X",
            x + (side - mc.font.width("X")) / 2,
            y + (side - 8) / 2,
            0xFFFFFFFF, false
        );
    }

    public static boolean press(double x, double y) {
        if (pressedScreen != null)
            return true;

        var screen = Minecraft.getInstance().gui.screen();

        if (screen == null
                || owner != screen
                || bounds == null
                || !bounds.contains(x, y))
            return false;

        pressedScreen = screen;
        pressedBounds = bounds;

        return true;
    }

    public static boolean release(double x, double y) {
        if (pressedScreen == null)
            return false;

        var screen = pressedScreen;
        var original = pressedBounds;

        try {
            if (screen == Minecraft.getInstance().gui.screen()
                    && owner == screen
                    && original.equals(bounds)
                    && original.contains(x, y)
                    && screen.shouldCloseOnEsc()) {

                if (screen instanceof AbstractContainerScreen<?>)
                    screen.onClose();
                else if (provider != null)
                    provider.close(screen);
            }
        } finally {
            pressedScreen = null;
            pressedBounds = null;
        }

        return true;
    }
}
