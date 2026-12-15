package sulcraft.qmkraft.core.settings;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import java.io.IOException;
import java.util.function.Supplier;
import sulcraft.qmkraft.core.action.ActionProvider;
import sulcraft.qmkraft.core.settings.InputSettings.Option;

/** Exposes explicitly approved player preferences to inputpack actions. */
public final class SettingsActions implements ActionProvider {
    private final Supplier<InputSettings> source;
    public SettingsActions() { this(InputSettings::current); }
    public SettingsActions(Supplier<InputSettings> source) { this.source = source; }

    private static Option option(String action) {
        return switch (action) {
            case "smart_eating" -> Option.SMART_EATING;
            case "auto_eat" -> Option.AUTO_EAT;
            case "resume_mining" -> Option.RESUME_MINING;
            case "toggle_gameplay_controls" -> Option.STREAM_DECK;
            case "toggle_hud" -> Option.HIDE_ALL;

            default -> null;
        };
    }
    @Override public boolean supports(String action) { return option(action) != null; }
    @Override public boolean isAvailable(String action) {
        var o = option(action);
        var s = source.get();
        return o != null && !s.readOnly() && s.lockedBy(o) == null;
    }
    @Override public boolean isActive(String action) {
        var o = option(action);
        if (o == Option.STREAM_DECK
                && source.get() == InputSettings.current()) {

            var hud = sulcraft.qmkraft.core.WidgetRuntime
                .hudVisibility();

            if (hud.hudEnabled())
                return hud.mode() ==
                    sulcraft.qmkraft.core.input.HudVisibility.Mode.STREAM_DECK;
        }

        return o != null && source.get().get(o);
    }
    @Override public void execute(String action) {
        var o = option(action);
        var s = source.get();
        if (o == null || s.readOnly() || s.lockedBy(o) != null) return;
        try {
            if (o == Option.STREAM_DECK
                    && s == InputSettings.current()) {

                var hud = sulcraft.qmkraft.core.WidgetRuntime
                    .hudVisibility();

                boolean deck = hud.mode() ==
                    sulcraft.qmkraft.core.input.HudVisibility.Mode.STREAM_DECK;

                if (!hud.hudEnabled())
                    deck = s.get(o);

                s.set(o, !deck);
                hud.resetAutomaticMode();

            } else {
                s.set(o, !s.get(o));
            }
        } catch (IOException e) {
            // A failed save must not disable the entire action namespace.
            Diagnostics.error(Category.SETTINGS, "[QMKraft] Could not save HUD setting: " + e.getMessage());
        }
    }
}
