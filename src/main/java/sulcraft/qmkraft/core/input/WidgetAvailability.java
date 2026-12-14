package sulcraft.qmkraft.core.input;

import sulcraft.qmkraft.core.WidgetDefinition;
import sulcraft.qmkraft.core.WidgetRuntime;

public final class WidgetAvailability {

    public enum State {
        AVAILABLE,
        UNAVAILABLE,
        HIDDEN
    }

    private static volatile BindingBackend backend;

    private WidgetAvailability() {}

    public static void setBackend(BindingBackend value) {
        backend = value;
    }

    public static State resolve(WidgetDefinition widget) {
        if (!WidgetRuntime.isVisible(widget))
            return State.HIDDEN;

        boolean available;

        if (widget.isPageAction()) {
            available = WidgetRuntime.canNavigate(widget.action());
        } else if (widget.isProviderAction()) {
            available = WidgetRuntime.actions()
                .isAvailable(widget.action());
        } else if (widget.isLayerAction()) {
            available = true;
        } else if (widget.suppressPrimary()) {
            // Preserve gesture-only controls during migration.
            available = true;
        } else if (widget.isBindingAction()) {
            var current = backend;

            available = current != null
                && current.supports(widget.action());
        } else {
            available = false;
        }

        return available
            ? State.AVAILABLE
            : State.UNAVAILABLE;
    }

    public static boolean interactive(WidgetDefinition widget) {
        return resolve(widget) == State.AVAILABLE;
    }
}
