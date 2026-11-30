package sulcraft.sultouchbuttons.core.profile;

import java.util.List;
import java.util.Map;

import static sulcraft.sultouchbuttons.core.profile.ProfileDefinition.*;

public final class DefaultProfile {
    private DefaultProfile() {}

    public static ProfileDefinition create() {
        return new ProfileDefinition(
            1,
            "default",
            "Default touchscreen layout",
            Map.of(
                "gameplay",
                new Layout(List.of(
                    button("prototype", "Ω", 0.045f, 0.08f),
                    button("prototype_second", "Ψ", 0.045f, 0.19f)
                ))
            )
        );
    }

    private static Widget button(
        String id, String label, float x, float y
    ) {
        return new Widget(
            id,
            "button",
            new Position("top_left", x, y),
            new Appearance(label, "rectangle", 0.09f, 0.09f),
            new Action(
                "binding",
                "controlify:change_perspective",
                "tap"
            )
        );
    }
}
