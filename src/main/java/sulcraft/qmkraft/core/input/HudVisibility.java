package sulcraft.qmkraft.core.input;

public final class HudVisibility {

    public enum Mode {
        FULL_TOUCH,
        STREAM_DECK,
        HIDDEN
    }

    private final AutomaticHudMode automatic =
        new AutomaticHudMode();

    private AutomaticHudMode.Policy previousPolicy;
    private AutomaticHudMode.Mode previousManual;

    private AutomaticHudMode.Policy policy() {
        var s = sulcraft.qmkraft.core.settings.InputSettings.current();

        return new AutomaticHudMode.Policy(
            s.get(sulcraft.qmkraft.core.settings.InputSettings.Option.AUTOMATIC_HUD)
                && s.lockedBy(sulcraft.qmkraft.core.settings.InputSettings.Option.STREAM_DECK) == null,
            s.get(sulcraft.qmkraft.core.settings.InputSettings.Option.CONTROLLER_TO_DECK),
            s.get(sulcraft.qmkraft.core.settings.InputSettings.Option.KEYBOARD_TO_DECK),
            s.get(sulcraft.qmkraft.core.settings.InputSettings.Option.WORLD_TOUCH_TO_FULL),
            s.get(sulcraft.qmkraft.core.settings.InputSettings.Option.CONSUME_RESTORE_TOUCH)
        );
    }

    private AutomaticHudMode.Mode manualMode() {
        return sulcraft.qmkraft.core.settings.InputSettings.current()
            .get(sulcraft.qmkraft.core.settings.InputSettings.Option.STREAM_DECK)
            ? AutomaticHudMode.Mode.STREAM_DECK
            : AutomaticHudMode.Mode.FULL_TOUCH;
    }

    private boolean hidden() {
        return override == Override.HIDE_ALL
            || sulcraft.qmkraft.core.settings.InputSettings.current()
                .get(sulcraft.qmkraft.core.settings.InputSettings.Option.HIDE_ALL);
    }

    private void synchronizePreferences(
        AutomaticHudMode.Mode manual,
        AutomaticHudMode.Policy policy
    ) {
        if (previousManual != manual
                || !policy.equals(previousPolicy)) {
            automatic.reset();
            previousManual = manual;
            previousPolicy = policy;
        }
    }

    public synchronized Mode mode() {
        var manual = manualMode();
        var policy = policy();

        synchronizePreferences(manual, policy);

        return Mode.valueOf(
            automatic.resolve(manual, hidden(), policy).name()
        );
    }

    public synchronized AutomaticHudMode.Transition automaticActivity(
        AutomaticHudMode.Activity activity
    ) {
        var manual = manualMode();
        var policy = policy();

        synchronizePreferences(manual, policy);

        return automatic.activity(
            activity, manual, hidden(), policy
        );
    }

    public synchronized void resetAutomaticMode() {
        automatic.reset();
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
