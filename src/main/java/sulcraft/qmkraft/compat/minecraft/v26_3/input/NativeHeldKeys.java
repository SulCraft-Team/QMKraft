package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import java.util.Set;

public final class NativeHeldKeys {

    private static volatile Set<String> held = Set.of();

    private NativeHeldKeys() {}

    public static boolean isDown(String name) {
        return held.contains(name)
            || NativeWorldActions.isDown(name);
    }

    public static void replace(Set<String> names) {
        held = Set.copyOf(names);
    }

    public static void clear() {
        held = Set.of();
        NativeWorldActions.clear();
    }
}
