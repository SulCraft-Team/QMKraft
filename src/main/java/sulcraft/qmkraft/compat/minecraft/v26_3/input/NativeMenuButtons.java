package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import sulcraft.qmkraft.core.input.TouchRuntime;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import sulcraft.qmkraft.core.WidgetRuntime;

public final class NativeMenuButtons {

    private static final String[] IDS = {"chat", "pause"};

    private record Contact(long device, long finger, long down) {}

    private static final Set<Contact> consumed = new HashSet<>();

    private NativeMenuButtons() {}

    public static NativeButtonRuntime.Bounds bounds(
        String id, int width, int height
    ) {
        if (!sulcraft.qmkraft.core.WidgetRuntime.hudVisibility().gameplayEnabled())
            return null;

        var control = WidgetRuntime.nativeControl(id);

        if (control != null && !control.isVisible())
            return null;

        float size = control != null && control.size() != null
            ? control.size() : 0.058f;

        int side = Math.min(
            Math.max(12, Math.round(height * size)),
            Math.min(width, height)
        );

        int x;
        int y;

        if (control != null && control.size() != null) {
            x = Math.round(width * control.x());
            y = Math.round(height * control.y());
        } else {
            x = width / 2 - side / 2;

            if ("pause".equals(id))
                x += side + Math.max(2, side / 6);

            y = Math.max(2, side / 8);
        }

        x = Math.max(0, Math.min(x, width - side));
        y = Math.max(0, Math.min(y, height - side));

        return new NativeButtonRuntime.Bounds(x, y, side);
    }

    public static boolean contains(
        float x, float y, int width, int height
    ) {
        for (String id : IDS) {
            var b = bounds(id, width, height);

            if (b != null && b.contains(x, y))
                return true;
        }

        return false;
    }

    public static void update() {
        var mc = Minecraft.getInstance();
        var fingers = TouchRuntime.tracker().snapshot();

        var down = new HashSet<Contact>();

        for (var finger : fingers) {
            down.add(new Contact(
                finger.deviceId(),
                finger.fingerId(),
                finger.downNanos()
            ));
        }

        consumed.retainAll(down);

        if (mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive())
            return;

        var window = mc.getWindow();

        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        for (var finger : fingers) {
            if (NativeWorldGestureRuntime.blockedByScreen(finger)
                    || NativeWidgetRouting.owns(finger))
                continue;

            var contact = new Contact(
                finger.deviceId(),
                finger.fingerId(),
                finger.downNanos()
            );

            if (consumed.contains(contact))
                continue;

            for (String id : IDS) {
                var b = bounds(id, w, h);

                if (b == null || !b.contains(
                        finger.startX() * w,
                        finger.startY() * h))
                    continue;

                consumed.add(contact);

                if ("chat".equals(id)) {
                    mc.gui.openChatScreen(
                        ChatComponent.ChatMethod.MESSAGE
                    );
                } else {
                    mc.pauseGame(false);
                }

                sulcraft.qmkraft.core.diagnostics.Diagnostics.debug(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/Menu] Opened " + id
                );

                return;
            }
        }
    }

    public static void render(GuiGraphicsExtractor graphics) {
        var mc = Minecraft.getInstance();

        if (mc.player == null || mc.gui.screen() != null)
            return;

        int w = graphics.guiWidth();
        int h = graphics.guiHeight();

        for (String id : IDS) {
            var b = bounds(id, w, h);

            if (b == null)
                continue;

            int x = b.x();
            int y = b.y();
            int s = b.side();

            graphics.fill(x, y, x + s, y + s, 0x80AAAAAA);

            graphics.fill(
                x + 1, y + 1,
                x + s - 1, y + s - 1,
                0x70202020
            );

            int cx = x + s / 2;
            int cy = y + s / 2;

            if ("pause".equals(id)) {
                int bar = Math.max(1, s / 8);
                int tall = Math.max(3, s / 4);

                graphics.fill(
                    cx - bar * 2, cy - tall,
                    cx - bar, cy + tall,
                    0xFFFFFFFF
                );

                graphics.fill(
                    cx + bar, cy - tall,
                    cx + bar * 2, cy + tall,
                    0xFFFFFFFF
                );
            } else {
                int a = Math.max(3, s / 4);
                int t = Math.max(1, s / 16);

                graphics.fill(
                    cx - a, cy - a,
                    cx + a, cy + a - t,
                    0xFFFFFFFF
                );

                graphics.fill(
                    cx - a + t, cy - a + t,
                    cx + a - t, cy + a - t * 2,
                    0xFF404040
                );

                graphics.fill(
                    cx - a + t, cy + a - t,
                    cx - a + t * 3, cy + a + t,
                    0xFFFFFFFF
                );
            }
        }
    }
}
