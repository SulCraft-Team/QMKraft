package sulcraft.qmkraft.core.appearance;

import sulcraft.qmkraft.core.action.ActionProvider;

public final class OpacityOverride implements ActionProvider {
    public static final String ACTION = "qmkraft:opacity_override";

    private boolean enabled;

    public boolean enabled() {
        return enabled;
    }

    public void reset() {
        enabled = false;
    }

    @Override
    public boolean supports(String action) {
        return "opacity_override".equals(action);
    }

    @Override
    public boolean isAvailable(String action) {
        return supports(action);
    }

    @Override
    public void execute(String action) {
        if (supports(action)) {
            enabled = !enabled;
        }
    }

    @Override
    public boolean isActive(String action) {
        return supports(action) && enabled;
    }
}
