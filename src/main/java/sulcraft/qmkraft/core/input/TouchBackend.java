package sulcraft.qmkraft.core.input;

import java.util.Set;

public interface TouchBackend {

    String id();

    Set<TouchCapability> capabilities();

    boolean ready();

    void install();

    TouchTracker tracker();

    boolean hasTouchActivity();

    boolean touchMousePressed();

    default boolean supports(TouchCapability capability) {
        return capabilities().contains(capability);
    }
}
