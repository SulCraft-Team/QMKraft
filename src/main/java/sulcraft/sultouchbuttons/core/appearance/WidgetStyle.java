package sulcraft.sultouchbuttons.core.appearance;

import sulcraft.sultouchbuttons.core.profile.ProfileDefinition;

public record WidgetStyle(
    Override active,
    Override pressed,
    Override pulse,
    Override unavailable,
    int pulseDurationMs
) {
    public static final WidgetStyle DEFAULT =
        new WidgetStyle(null, null, null, null, 0);

    public record Override(
        String label,
        Float opacity
    ) {}

    public record Resolved(
        String label,
        float opacity,
        boolean highlighted
    ) {}

    private static Override convert(
        ProfileDefinition.AppearanceOverride value
    ) {
        return value == null ? null :
            new Override(value.label(), value.opacity());
    }

    public static WidgetStyle from(
        ProfileDefinition.Appearance appearance
    ) {
        var pulse = appearance.pulse();

        return new WidgetStyle(
            convert(appearance.active()),
            convert(appearance.pressed()),
            pulse == null ? null :
                new Override(pulse.label(), pulse.opacity()),
            convert(appearance.unavailable()),
            pulse == null ? 0 : pulse.durationMs()
        );
    }

    private static Resolved apply(
        Resolved base,
        Override override
    ) {
        if (override == null) return base;

        return new Resolved(
            override.label() == null
                ? base.label() : override.label(),
            override.opacity() == null
                ? base.opacity() : override.opacity(),
            base.highlighted()
        );
    }

    public Resolved resolve(
        String label,
        float opacity,
        boolean available,
        boolean isActive,
        boolean isPressed,
        boolean isPulsing
    ) {
        if (!available) {
            return apply(
                new Resolved(label, opacity * 0.35f, false),
                unavailable
            );
        }

        var result = new Resolved(
            label,
            opacity,
            false
        );

        if (isActive) {
            result = apply(
                new Resolved(label, 1.0f, true),
                active
            );
        } else if (isPulsing) {
            result = apply(
                new Resolved(label, 1.0f, true),
                pulse
            );
        }

        if (isPressed) {
            result = apply(
                new Resolved(
                    result.label(),
                    pressed == null && !isActive
                        ? 1.0f : result.opacity(),
                    true
                ),
                pressed
            );
        }

        return result;
    }
}
