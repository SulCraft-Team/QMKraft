package sulcraft.qmkraft.core.settings;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import java.io.IOException;

public final class GeneratedGrid {

    private GeneratedGrid() {}

    private static final InputSettings.Option OPTION =
        InputSettings.Option.FIXED_GRID;

    public static boolean fixed() {
        return InputSettings.current().get(OPTION);
    }

    public static String label() {
        return fixed() ? "Grid: Fixed" : "Grid: Auto";
    }

    public static boolean editable() {
        var settings = InputSettings.current();

        return !settings.readOnly()
            && settings.lockedBy(OPTION) == null;
    }

    public static void toggle() {
        if (!editable()) return;

        try {
            InputSettings.current().set(OPTION, !fixed());

            Diagnostics.info(Category.SETTINGS, "[QMKraft/Layout] " + label());
        } catch (IOException error) {
            Diagnostics.error(Category.SETTINGS, "[QMKraft/Layout] " + error.getMessage());
        }
    }
}
