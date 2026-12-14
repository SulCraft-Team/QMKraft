package sulcraft.qmkraft.compat.bundlefix.v26_3;

/**
 * Shared rendering and hit-testing geometry.
 * No Minecraft or controller dependencies.
 */
public record BundlePanelLayout(
    int columns,
    int rows,
    int page,
    int pages,
    int firstIndex,
    int visibleCount
) {
    public static final int SLOT = 24;

    public static BundlePanelLayout create(
        int count, int screenWidth, int screenHeight, int requestedPage
    ) {
        count = Math.max(1, count);

        int maxColumns = Math.max(1,
            Math.min(8, (screenWidth - 8) / SLOT));

        int availableRows = Math.max(1,
            (screenHeight - 28) / SLOT);

        int columns = Math.min(4, maxColumns);

        while (columns < maxColumns
                && (long) columns * availableRows < count)
            columns++;

        int rows = Math.min(availableRows,
            (count - 1) / columns + 1);

        if ((long) columns * rows < count) {
            rows = Math.max(1,
                (screenHeight - 52) / SLOT);
        }

        int capacity = columns * rows;
        int pages = (count - 1) / capacity + 1;

        int page = Math.max(0,
            Math.min(requestedPage, pages - 1));

        int first = page * capacity;
        int visible = Math.min(capacity, count - first);

        return new BundlePanelLayout(
            columns, rows, page, pages, first, visible
        );
    }

    public int width() {
        return columns * SLOT;
    }

    public int gridHeight() {
        return rows * SLOT;
    }

    public int height() {
        return gridHeight() + (pages > 1 ? 24 : 0) + 20;
    }

    public int indexAt(double x, double y) {
        if (x < 0 || x >= width()
                || y < 0 || y >= gridHeight())
            return -1;

        int col = (int) x / SLOT;
        int row = (int) y / SLOT;
        int local = row * columns + col;

        return local < visibleCount ? firstIndex + local : -1;
    }
}
