package sulcraft.qmkraft.core.layout;

import java.util.List;
import java.util.function.ToIntFunction;

public final class AdaptiveGrid {
    private AdaptiveGrid() {}

    public static int[] columnWidths(
        List<String> labels,
        int columns,
        int minimumWidth,
        int availableWidth,
        int gap,
        int padding,
        ToIntFunction<String> measure
    ) {
        if (columns < 1)
            throw new IllegalArgumentException("Invalid column count");

        int[] widths = new int[columns];

        java.util.Arrays.fill(widths, minimumWidth);

        for (int i = 0; i < labels.size(); i++) {
            int column = i % columns;

            widths[column] = Math.max(
                widths[column],
                measure.applyAsInt(labels.get(i)) + padding * 2
            );
        }

        int budget = Math.max(
            columns,
            availableWidth - gap * (columns - 1)
        );

        int total = java.util.Arrays.stream(widths).sum();

        if (total > budget) {
            for (int i = 0; i < columns; i++) {
                widths[i] = Math.max(
                    1,
                    (int)((long) widths[i] * budget / total)
                );
            }
        }

        return widths;
    }
}
