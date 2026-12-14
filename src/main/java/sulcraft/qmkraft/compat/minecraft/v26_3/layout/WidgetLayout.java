package sulcraft.qmkraft.compat.minecraft.v26_3.layout;

import java.util.*;
import sulcraft.qmkraft.core.settings.GeneratedGrid;
import net.minecraft.client.Minecraft;

import sulcraft.qmkraft.core.WidgetDefinition;
import sulcraft.qmkraft.core.WidgetGeometry;
import sulcraft.qmkraft.core.WidgetRuntime;

public final class WidgetLayout {
    private WidgetLayout() {}

    private static int contentWidth(
        String label,
        int available,
        int gap,
        int height,
        boolean fixed
    ) {
        if (fixed) {
            return Math.max(
                1,
                Math.min(
                    Math.max(24, Math.round(height * 1.9f)),
                    (available - 4 * gap) / 5
                )
            );
        }

        return Math.min(
            available,
            Math.max(
                24,
                Minecraft.getInstance().font.width(label) + 12
            )
        );
    }

    public static String fitLabel(String label, int limit) {
        var font = Minecraft.getInstance().font;

        if (font.width(label) <= limit)
            return label;

        String ellipsis = "…";
        int remaining = limit - font.width(ellipsis);

        if (remaining <= 0)
            return "";

        // Prefer to preserve the last word.
        int lastSpace = label.lastIndexOf(' ');

        String suffix = lastSpace >= 0
            ? label.substring(lastSpace + 1)
            : label;

        int suffixBudget = Math.max(0, remaining - 8);

        if (font.width(suffix) > suffixBudget) {
            suffix = "";
            int index = label.length();

            while (index > 0) {
                int previous = label.offsetByCodePoints(index, -1);

                String candidate = label.substring(previous);

                if (font.width(candidate) > remaining / 2)
                    break;

                suffix = candidate;
                index = previous;
            }
        }

        String prefix = font.plainSubstrByWidth(
            label,
            Math.max(0, remaining - font.width(suffix))
        ).stripTrailing();

        String result = prefix + ellipsis + suffix;

        if (font.width(result) > limit)
            return font.plainSubstrByWidth(result, limit);

        return result;
    }

    private static boolean isGeneratedEntry(
        WidgetDefinition widget
    ) {
        return widget.id().startsWith("keydir_binding_")
            || widget.action().startsWith("keydirectory:open/")
            || widget.action().startsWith("modmenu:config/");
    }

    private static boolean isGeneratedNavigation(
        WidgetDefinition widget
    ) {
        return widget.action().startsWith("keydirectory:")
                && !isGeneratedEntry(widget)
            || widget.action().equals("modmenu:previous")
            || widget.action().equals("modmenu:next")
            || widget.action().equals("modmenu:grid");
    }

    public static boolean isFlowWidget(
        WidgetDefinition widget
    ) {
        return isGeneratedEntry(widget)
            || isGeneratedNavigation(widget);
    }

    public static List<Integer> pageStarts(
        List<String> labels
    ) {
        var mc = Minecraft.getInstance();
        var window = mc.getWindow();

        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        int left = Math.round(w * 0.015f);
        int right = Math.round(w * 0.64f);
        int available = Math.max(1, right - left);
        int gap = Math.max(3, Math.round(h * 0.006f));

        var starts = new ArrayList<Integer>();
        starts.add(0);

        int x = left;
        int column = 0;
        int row = 0;

        for (int i = 0; i < labels.size(); i++) {

            int width = contentWidth(
                labels.get(i),
                available, gap,
                Math.max(14, Math.round(h * 0.045f)),
                GeneratedGrid.fixed()
            );

            if (column >= 5
                    || (x != left && x + width > right)) {
                x = left;
                column = 0;
                row++;
            }

            if (row >= 5) {
                starts.add(i);
                row = 0;
            }

            x += width + gap;
            column++;
        }

        return List.copyOf(starts);
    }

    private static int flow(
        List<WidgetDefinition> widgets,
        Map<String, WidgetGeometry> result,
        int left, int top, int right,
        int gap, int height,
        boolean fixed
    ) {
        var font = Minecraft.getInstance().font;

        int available = Math.max(1, right - left);

        int x = left;
        int y = top;
        int column = 0;

        for (var widget : widgets) {

            int width = contentWidth(
                widget.label(),
                available, gap, height, fixed
            );

            if (column >= 5
                    || (x != left && x + width > right)) {
                column = 0;
                x = left;
                y += height + gap;
            }

            result.put(
                widget.id(),
                new WidgetGeometry(
                    x, y, width, height
                )
            );

            x += width + gap;
            column++;
        }

        return widgets.isEmpty()
            ? top
            : y + height + gap;
    }


    public static Map<String, WidgetGeometry> resolve(
        List<WidgetDefinition> widgets, int w, int h
    ) {
        var result = new HashMap<String, WidgetGeometry>();

        for (var widget : widgets)
            result.put(widget.id(), widget.resolve(w, h));

        var entries = widgets.stream()
            .filter(WidgetLayout::isGeneratedEntry)
            .toList();

        var navigation = widgets.stream()
            .filter(WidgetLayout::isGeneratedNavigation)
            .toList();

        if (entries.isEmpty() && navigation.isEmpty())
            return result;

        boolean configs =
            WidgetRuntime.currentPage().equals("mods/configs");

        int left = Math.round(w * 0.015f);

        int top = Math.round(
            h * 0.115f
        );

        int right = Math.round(w * 0.64f);

        int gap = Math.max(3, Math.round(h * 0.006f));

        int height = Math.max(14, Math.round(h * 0.045f));

        int nextY = flow(
            entries, result,
            left, top, right,
            gap, height, GeneratedGrid.fixed()
        );

        flow(
            navigation, result,
            left, nextY, right,
            gap, height, false
        );

        return result;
    }
}
