package sulcraft.sultouchbuttons.core;

import sulcraft.sultouchbuttons.core.profile.ProfileDefinition;
import sulcraft.sultouchbuttons.core.profile.ProfileValidator;

public final class WidgetRuntime {
    private static WidgetRegistry registry =
        new WidgetRegistry();

    private static java.util.Map<
        String, ProfileDefinition.NativeControl
    > nativeControls = java.util.Map.of();

    public static ProfileDefinition.NativeControl
        nativeControl(String id) {

        return nativeControls.get(id);
    }

    private WidgetRuntime() {}

    public static WidgetRegistry registry() {
        return registry;
    }

    public static void activate(
        ProfileDefinition profile,
        String layoutId
    ) {
        ProfileValidator.validate(profile);

        var layout = profile.layouts().get(layoutId);

        if (layout == null) {
            throw new IllegalArgumentException(
                "Unknown layout: " + layoutId
            );
        }

        var next = new WidgetRegistry();

        for (var widget : layout.widgets()) {
            next.register(new WidgetDefinition(
                widget.id(),
                widget.appearance().label(),
                widget.action().id(),
                widget.action().mode(),
                widget.position().x(),
                widget.position().y(),
                widget.appearance().width(),
                widget.appearance().height(),
                widget.appearance().effectiveOpacity()
            ));
        }

        registry.clearClaims();
        registry = next;
        nativeControls = layout.nativeControls();
    }
}
