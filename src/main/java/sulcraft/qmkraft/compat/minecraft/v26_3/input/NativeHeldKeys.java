package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import java.util.Set;

public final class NativeHeldKeys {

    private static volatile Set<String> held = Set.of();

    private static volatile Set<String> widgetHeld = Set.of();

    public static void replaceWidgetKeys(Set<String> names) {
        widgetHeld = Set.copyOf(names);
    }

    public static void clearWidgetKeys() {
        widgetHeld = Set.of();
    }


    private NativeHeldKeys() {}

    public static boolean isDown(String name) {
        return held.contains(name)
            || widgetHeld.contains(name)
            || NativeWorldActions.isDown(name);
    }

    public static void replace(Set<String> names) {
        held = Set.copyOf(names);
    }

    public static void clearGameplay() {
        held = Set.of();
        NativeWorldActions.clear();
    }

    public static void clear() {
        clearGameplay();
        clearWidgetKeys();
    }
}
