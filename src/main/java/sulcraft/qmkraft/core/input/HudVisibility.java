package sulcraft.qmkraft.core.input;

public final class HudVisibility {

    public enum Mode {
        FULL_TOUCH,
        STREAM_DECK,
        HIDDEN
    }

    public Mode mode() {
        var settings = sulcraft.qmkraft.core.settings
            .InputSettings.current();

        if (override == Override.HIDE_ALL
                || settings.get(sulcraft.qmkraft.core.settings
                    .InputSettings.Option.HIDE_ALL))
            return Mode.HIDDEN;

        if (settings.get(sulcraft.qmkraft.core.settings
                .InputSettings.Option.STREAM_DECK))
            return Mode.STREAM_DECK;

        if (!sulcraft.qmkraft.compat.enhanced
                .EnhancedPresence.supported())
            return Mode.STREAM_DECK;

        return Mode.FULL_TOUCH;
    }

    public boolean gameplayEnabled() {
        return mode() == Mode.FULL_TOUCH;
    }

    public boolean hudEnabled() {
        return mode() != Mode.HIDDEN;
    }


    public enum Source {
        TOUCH,
        KEYBOARD_MOUSE,
        CONTROLLER
    }

    public enum Policy {
        INHERIT,
        AUTO,
        ALWAYS,
        HIDDEN
    }

    public enum Override {
        DEFAULT,
        SHOW_ALL,
        HIDE_ALL
    }

    private volatile Source source = Source.TOUCH;
    private volatile Override override = Override.DEFAULT;

    public void activity(Source source) {
        this.source = source;
    }

    public Source source() {
        return source;
    }

    public void setOverride(Override override) {
        this.override = override;
    }

    public Override override() {
        return override;
    }

    public boolean visible(
        Policy widget,
        Policy layer,
        Policy pack,
        boolean held
    ) {
        Policy policy = widget;

        if (policy == null || policy == Policy.INHERIT)
            policy = layer;

        if (policy == null || policy == Policy.INHERIT)
            policy = pack;

        if (policy == null || policy == Policy.INHERIT)
            policy = Policy.AUTO;

        if (!hudEnabled())
            return false;

        if (policy == Policy.HIDDEN)
            return false;

        if (override == Override.SHOW_ALL)
            return true;

        if (mode() == Mode.STREAM_DECK)
            return true;


        if (held)
            return true;

        return policy == Policy.ALWAYS
            || source == Source.TOUCH;
    }
}
