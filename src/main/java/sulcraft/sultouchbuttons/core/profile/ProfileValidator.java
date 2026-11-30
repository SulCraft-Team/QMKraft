package sulcraft.sultouchbuttons.core.profile;

import java.util.HashSet;

public final class ProfileValidator {
    private ProfileValidator() {}

    private static void require(
        boolean condition, String message
    ) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    public static boolean validId(String id) {
        return id != null
            && id.matches("[a-z0-9][a-z0-9_-]{0,63}");
    }

    private static boolean validPagePath(String path) {
        return path != null
            && path.length() <= 256
            && path.matches(
                "[a-z0-9][a-z0-9_-]{0,63}"
                + "(/[a-z0-9][a-z0-9_-]{0,63})*"
            );
    }

    private static boolean normalized(float value) {
        return Float.isFinite(value)
            && value >= 0
            && value <= 1;
    }

    public static void validate(ProfileDefinition profile) {
        require(profile != null, "Missing profile");

        require(
            profile.schemaVersion() == 1,
            "Unsupported profile schema version"
        );

        require(validId(profile.id()), "Invalid profile ID");

        require(
            profile.name() != null
                && !profile.name().isBlank()
                && profile.name().length() <= 128,
            "Invalid profile name"
        );

        require(
            profile.layouts() != null
                && profile.layouts().containsKey("gameplay"),
            "Missing gameplay layout"
        );

        require(
            profile.layouts().size() <= 128,
            "Too many layouts"
        );

        for (var entry : profile.layouts().entrySet()) {
            require(
                validId(entry.getKey()),
                "Invalid layout ID"
            );

            var layout = entry.getValue();

            require(
                layout != null && layout.widgets() != null,
                "Missing widget list"
            );

            require(
                layout.widgets().size() <= 256,
                "Too many widgets"
            );

            require(
                layout.nativeControls().size() <= 128,
                "Too many native control overrides"
            );

            for (var nativeEntry :
                    layout.nativeControls().entrySet()) {

                require(
                    validId(nativeEntry.getKey()),
                    "Invalid native control ID"
                );

                var control = nativeEntry.getValue();

                require(
                    control != null,
                    "Missing native control definition"
                );

                boolean hasGeometry =
                    control.x() != null
                    || control.y() != null
                    || control.size() != null;

                if (hasGeometry) {
                    require(
                        control.x() != null
                        && control.y() != null
                        && control.size() != null,
                        "Native geometry requires x, y and size"
                    );

                    require(
                        normalized(control.x())
                        && normalized(control.y())
                        && normalized(control.size())
                        && control.size() > 0,
                        "Invalid native control geometry"
                    );
                }
            }

            require(
                layout.layers().size() <= 64,
                "Too many layers"
            );

            require(
                layout.pages().size() <= 256,
                "Too many pages"
            );

            require(
                layout.pages().isEmpty()
                    || layout.pages().containsKey("home"),
                "Missing home page"
            );

            for (var page : layout.pages().entrySet()) {
                String path = page.getKey();

                require(validPagePath(path),
                    "Invalid page path: " + path);

                int slash = path.lastIndexOf('/');

                if (slash >= 0) {
                    require(
                        layout.pages().containsKey(
                            path.substring(0, slash)),
                        "Missing parent page: " + path
                    );
                }

                require(page.getValue().size() <= 64,
                    "Too many page layers");

                var unique = new HashSet<String>();

                for (String id : page.getValue()) {
                    require(
                        validId(id)
                            && layout.layers().containsKey(id),
                        "Unknown page layer: " + id
                    );

                    require(unique.add(id),
                        "Duplicate page layer: " + id);
                }
            }

            validateWidgets(
                layout.widgets(), layout.layers(),
                layout.pages()
            );

            for (var layerEntry : layout.layers().entrySet()) {
                require(
                    validId(layerEntry.getKey()),
                    "Invalid layer ID"
                );

                var layer = layerEntry.getValue();

                require(layer != null, "Missing layer");

                require(
                    layer.hide().size() <= 256,
                    "Too many hidden widgets"
                );

                for (String id : layer.hide()) {
                    require(validId(id), "Invalid hidden widget ID");
                }

                validateWidgets(
                    layer.widgets(), layout.layers(), layout.pages()
                );
            }
        }
    }

    private static void validateAppearanceOverride(
        ProfileDefinition.AppearanceOverride style
    ) {
        if (style == null) return;

        require(
            style.label() == null
                || style.label().length() <= 128,
            "Invalid state label"
        );

        require(
            style.opacity() == null
                || normalized(style.opacity()),
            "Invalid state opacity"
        );
    }

    private static void validateWidgets(
        java.util.List<ProfileDefinition.Widget> widgets,
        java.util.Map<String, ProfileDefinition.Layer> layers,
        java.util.Map<String, java.util.List<String>> pages
    ) {
        require(widgets.size() <= 256, "Too many widgets");

        var ids = new HashSet<String>();

        for (var widget : widgets) {
            require(widget != null, "Null widget");

            require(
                validId(widget.id()),
                "Invalid widget ID"
            );

            require(
                ids.add(widget.id()),
                "Duplicate widget: " + widget.id()
            );

            require(
                "button".equals(widget.type()),
                "Unsupported widget type: " + widget.type()
            );

            var position = widget.position();
            var appearance = widget.appearance();
            var action = widget.action();

            require(position != null, "Missing position");
            require(appearance != null, "Missing appearance");
            require(action != null, "Missing action");

            require(
                "top_left".equals(position.anchor()),
                "Unsupported anchor"
            );

            require(
                normalized(position.x())
                    && normalized(position.y()),
                "Invalid position"
            );

            require(
                normalized(appearance.width())
                    && appearance.width() > 0
                    && normalized(appearance.height())
                    && appearance.height() > 0,
                "Invalid widget dimensions"
            );

            require(
                appearance.label() != null
                    && appearance.label().length() <= 128,
                "Invalid widget label"
            );

            require(
                normalized(appearance.effectiveOpacity()),
                "Invalid widget opacity"
            );

            validateAppearanceOverride(appearance.active());
            validateAppearanceOverride(appearance.pressed());
            validateAppearanceOverride(appearance.unavailable());

            if (appearance.pulse() != null) {
                var pulse = appearance.pulse();

                require(
                    pulse.durationMs() >= 0
                        && pulse.durationMs() <= 10000,
                    "Invalid pulse duration"
                );

                validateAppearanceOverride(
                    new ProfileDefinition.AppearanceOverride(
                        pulse.label(), pulse.opacity()
                    )
                );
            }

            require(
                "rectangle".equals(appearance.shape()),
                "Unsupported shape"
            );

            if ("page".equals(action.type())) {
                require("tap".equals(action.mode()),
                    "Page navigation requires tap mode");

                String target = action.id();

                require(
                    target != null && (
                        "@back".equals(target)
                        || "@parent".equals(target)
                        || "home".equals(target)
                        || pages.containsKey(target)
                    ),
                    "Unknown page destination: " + target
                );

            } else if ("layer".equals(action.type())) {
                require(
                    layers.containsKey(action.id()),
                    "Unknown layer: " + action.id()
                );

                require(
                    "toggle".equals(action.mode()),
                    "Unsupported layer activation mode"
                );
            } else if ("provider".equals(action.type())) {
                require(
                    "tap".equals(action.mode()),
                    "Provider actions currently require tap mode"
                );

                require(
                    action.id() != null
                        && action.id().length() <= 256
                        && action.id().matches(
                            "[a-z0-9_.-]+:[a-z0-9/._-]+"
                        ),
                    "Invalid provider action identifier"
                );
            } else {
                require(
                    "binding".equals(action.type()),
                    "Unsupported action type"
                );

                require(
                    "tap".equals(action.mode())
                        || "hold".equals(action.mode())
                        || "toggle".equals(action.mode()),
                    "Unsupported activation mode"
                );

                require(
                    action.id() != null
                        && action.id().length() <= 256
                        && action.id().matches(
                            "[a-z0-9_.-]+:[a-z0-9/._-]+"
                        ),
                    "Invalid binding identifier"
                );
            }
        }
    }
}
