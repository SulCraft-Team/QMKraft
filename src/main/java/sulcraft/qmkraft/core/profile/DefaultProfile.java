package sulcraft.qmkraft.core.profile;

import java.util.List;
import java.util.Map;

import static sulcraft.qmkraft.core.profile.ProfileDefinition.*;

public final class DefaultProfile {
    private DefaultProfile() {}

    public static ProfileDefinition create() {
        return new ProfileDefinition(
            1,
            "default",
            "Default touchscreen layout",
            Map.of(
                "gameplay",
                new Layout(List.of())
            )
        );
    }
}
