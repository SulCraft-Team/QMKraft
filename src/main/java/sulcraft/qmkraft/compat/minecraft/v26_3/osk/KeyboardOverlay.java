package sulcraft.qmkraft.compat.minecraft.v26_3.osk;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.events.GuiEventListener;

import sulcraft.qmkraft.core.osk.KeyboardLayout;
import sulcraft.qmkraft.core.osk.KeyboardRuntime;
import sulcraft.qmkraft.core.osk.KeyboardState;
import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

public final class KeyboardOverlay {
    private static final MinecraftKeyboardHost HOST =
        new MinecraftKeyboardHost();

    private static final KeyboardState STATE =
        new KeyboardState();

    private static KeyboardLayout layout;
    private static boolean attempted;
    private static Screen owner;
    private static GuiEventListener field;
    private static boolean hidden;
    private static boolean captured;
    private static int top;
    private static int width;
    private static int height;

    private record Cell(
        int left, int top, int right, int bottom,
        KeyboardLayout.Key key
    ) {
        boolean contains(double x, double y) {
            return x >= left && x < right
                && y >= top && y < bottom;
        }
    }

    private static List<Cell> cells = List.of();

    private KeyboardOverlay() {}

    public static boolean enabled() {
        return true; // Temporary OSK runtime testing
    }

    private static boolean load() {
        if (!attempted) {
            attempted = true;

            try {
                layout = KeyboardRuntime.load("en-US")
                    .orElse(null);
            } catch (Exception error) {
                Diagnostics.warn(
                    Category.COMPATIBILITY,
                    "Unable to load OSK layout",
                    error
                );
            }
        }

        return layout != null;
    }

    private static void update(Screen screen, int w, int h) {
        var next = MinecraftKeyboardHost.focusedField(screen);

        if (owner != screen || field != next) {
            owner = screen;
            field = next;
            hidden = false;
            STATE.reset();
        }

        width = w;
        height = h;
        cells = List.of();
        top = h;

        if (field == null || !load() || w < 32 || h < 40)
            return;

        if (hidden) {
            top = h - 16;
            return;
        }

        int panelHeight = Math.min(140, h / 2);
        top = h - panelHeight;

        int rowHeight = Math.max(
            1, (panelHeight - 16) / layout.rows().size()
        );

        int y = top + 14;
        var result = new ArrayList<Cell>();

        for (var row : layout.rows()) {
            float total = 0;

            for (var key : row)
                total += key.width();

            float position = 2;

            for (var key : row) {
                float keyWidth =
                    (w - 4) * key.width() / total;

                int left = Math.round(position);
                int right = Math.round(position + keyWidth);

                result.add(new Cell(
                    left, y, right,
                    y + rowHeight, key
                ));

                position += keyWidth;
            }

            y += rowHeight;
        }

        cells = List.copyOf(result);
    }

    private static String label(KeyboardLayout.Key key) {
        if (key.text() == null)
            return key.label();

        boolean letter = key.text().codePoints()
            .allMatch(Character::isLetter);

        boolean upper = letter
            ? STATE.shift() != STATE.caps()
            : STATE.shift();

        return upper && key.shifted() != null
            ? key.shifted() : key.label();
    }


    public static int upwardOffset() {
        if (!enabled() || hidden || field == null
                || owner != Minecraft.getInstance().gui.screen()
                || !HOST.available() || layout == null)
            return 0;

        if (!(field instanceof
                net.minecraft.client.gui.components.AbstractWidget widget))
            return 0;

        return sulcraft.qmkraft.core.viewport.GuiViewport
            .upwardOffset(
                true,
                widget.getY() + widget.getHeight(),
                top,
                4
            );
    }

    public static void prepare(
            Screen screen, int width, int height) {
        if (enabled())
            update(screen, width, height);
    }

    public static boolean captured() {
        return captured;
    }

    public static boolean press(double x, double y) {
        if (!enabled())
            return false;

        var mc = Minecraft.getInstance();
        var screen = mc.gui.screen();

        if (screen == null || screen != owner
                || field == null || !HOST.available())
            return false;

        if (hidden) {
            if (x >= width - 48 && y >= height - 16) {
                captured = true;
                hidden = false;
                return true;
            }

            return false;
        }

        if (y < top || y >= height || x < 0 || x >= width)
            return false;

        captured = true;

        if (y < top + 14) {
            if (x >= width - 48)
                hidden = true;

            return true;
        }

        for (var cell : cells) {
            if (cell.contains(x, y)) {
                STATE.press(cell.key(), HOST);
                break;
            }
        }

        return true;
    }

    public static boolean release() {
        if (!captured)
            return false;

        captured = false;
        return true;
    }

    public static boolean covers(double x, double y) {
        return enabled()
            && owner == Minecraft.getInstance().gui.screen()
            && field != null
            && HOST.available()
            && y >= top && y < height
            && x >= (hidden ? width - 48 : 0)
            && x < width;
    }

    public static void render(
            Screen screen,
            GuiGraphicsExtractor graphics) {

        update(screen, graphics.guiWidth(), graphics.guiHeight());

        if (field == null || !load())
            return;

        var font = Minecraft.getInstance().font;

        graphics.nextStratum();

        if (hidden) {
            graphics.fill(
                width - 48, height - 16,
                width, height, 0xFF202328
            );

            graphics.text(
                font, "Keyboard",
                width - 46, height - 12,
                0xFFFFFFFF, false
            );

            return;
        }

        graphics.fill(0, top, width, height, 0xFF202328);

        graphics.text(
            font, "QMKraft Keyboard",
            4, top + 3, 0xFFDDDDDD, false
        );

        graphics.fill(
            width - 48, top + 1,
            width - 2, top + 13,
            0xFF454950
        );

        graphics.text(
            font, "Hide",
            width - 36, top + 3,
            0xFFFFFFFF, false
        );

        for (var cell : cells) {
            var key = cell.key();

            boolean active =
                ("SHIFT".equals(key.action()) && STATE.shift())
                || ("CAPS".equals(key.action()) && STATE.caps());

            graphics.fill(
                cell.left(), cell.top(),
                Math.max(cell.left(), cell.right() - 1),
                cell.bottom() - 1,
                active ? 0xFF777D87 : 0xFF454950
            );

            String label = label(key);

            if (font.width(label)
                    <= cell.right() - cell.left() - 2) {
                graphics.text(
                    font, label,
                    (cell.left() + cell.right()
                        - font.width(label)) / 2,
                    cell.top() + Math.max(
                        0, (cell.bottom() - cell.top() - 8) / 2
                    ),
                    0xFFFFFFFF, false
                );
            }
        }
    }
}
