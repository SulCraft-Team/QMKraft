package sulcraft.qmkraft.compat.minecraft.v26_3.layout;

import java.util.*;
import net.minecraft.client.Minecraft;

import sulcraft.qmkraft.core.WidgetDefinition;
import sulcraft.qmkraft.core.WidgetGeometry;
import sulcraft.qmkraft.core.layout.AdaptiveGrid;

public final class WidgetLayout {
    private WidgetLayout() {}

    public static Map<String, WidgetGeometry> resolve(
        List<WidgetDefinition> widgets, int w, int h
    ) {
        var result = new HashMap<String, WidgetGeometry>();

        for (var widget : widgets)
            result.put(widget.id(), widget.resolve(w, h));

        var entries = widgets.stream()
            .filter(widget ->
                widget.isProviderAction()
                && widget.action().startsWith("modmenu:config/")
            )
            .toList();

        if (entries.isEmpty()) return result;

        var font = Minecraft.getInstance().font;

        int left = Math.round(w * 0.015f);
        int top = Math.round(h * 0.115f);
        int gap = Math.max(4, Math.round(h * 0.012f));
        int height = Math.max(12, Math.round(h * 0.065f));

        int[] widths = AdaptiveGrid.columnWidths(
            entries.stream().map(WidgetDefinition::label).toList(),
            2,
            Math.max(12, Math.round(h * 0.26f)),
            Math.round(w * 0.70f) - left,
            gap,
            6,
            font::width
        );

        for (int i = 0; i < entries.size(); i++) {
            int column = i % 2;
            int row = i / 2;

            int x = left;
            if (column == 1) x += widths[0] + gap;

            int y = top + row *
                Math.max(height + 2, Math.round(h * 0.075f));

            result.put(
                entries.get(i).id(),
                new WidgetGeometry(
                    x, y, widths[column], height
                )
            );
        }

        return result;
    }
}
