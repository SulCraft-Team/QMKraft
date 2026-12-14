package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import java.util.Set;

import sulcraft.qmkraft.core.input.TouchBackend;
import sulcraft.qmkraft.core.input.TouchCapability;
import sulcraft.qmkraft.core.input.TouchTracker;

public final class SdlTouchBackend
        implements TouchBackend {

    public static final SdlTouchBackend INSTANCE =
        new SdlTouchBackend();

    private static final Set<TouchCapability> CAPABILITIES =
        Set.of(
            TouchCapability.ABSOLUTE_POSITION,
            TouchCapability.MULTITOUCH,
            TouchCapability.FINGER_IDENTITY,
            TouchCapability.PRESSURE,
            TouchCapability.SYNTHETIC_MOUSE_IDENTIFICATION,
            TouchCapability.FOCUS_RESET
        );

    private SdlTouchBackend() {}

    @Override
    public String id() {
        return "qmkraft:sdl";
    }

    @Override
    public Set<TouchCapability> capabilities() {
        return CAPABILITIES;
    }

    @Override
    public boolean ready() {
        return SdlTouchSource.ready();
    }

    @Override
    public void install() {
        SdlTouchSource.install();
    }

    @Override
    public TouchTracker tracker() {
        return SdlTouchSource.tracker();
    }

    @Override
    public boolean hasTouchActivity() {
        return SdlTouchSource.hasTouchActivity();
    }

    @Override
    public boolean touchMousePressed() {
        return SdlTouchSource.touchMousePressed();
    }
}
