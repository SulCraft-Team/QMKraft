package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import java.util.HashSet;

import net.minecraft.client.Minecraft;

import sulcraft.qmkraft.core.WidgetRuntime;

public final class NativeWidgetOutput {

    private static final NativeBindingBackend BACKEND =
        new NativeBindingBackend();

    private static java.util.Set<String> previous =
        java.util.Set.of();

    private NativeWidgetOutput() {}

    public static void update() {
        var mc = Minecraft.getInstance();

        if (mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive()) {
            clear();
            return;
        }

        var registry = WidgetRuntime.registry();

        if (!WidgetRuntime.hudVisibility().hudEnabled()) {
            registry.clearClaims();
            clear();
            return;
        }

        var actions = new HashSet<String>();
        var held = new HashSet<String>();

        for (var widget : registry.widgets()) {
            if (!widget.isBindingAction()
                    || widget.suppressPrimary())
                continue;

            if (!"hold".equals(widget.mode())
                    && !"toggle".equals(widget.mode()))
                continue;

            actions.add(widget.action());
        }

        for (String action : actions) {
            String key = BACKEND.keyName(action);

            if (key == null)
                continue;

            if (registry.sampleBinding(action)) {
                held.add(key);
            }
        }

        for (String key : held) {
            if (!previous.contains(key))
                NativeWidgetClicks.tap(key);
        }

        previous = java.util.Set.copyOf(held);

        NativeHeldKeys.replaceWidgetKeys(held);
    }

    public static void clear() {
        previous = java.util.Set.of();
        NativeHeldKeys.clearWidgetKeys();
        NativeWidgetClicks.clear();
    }
}
