package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3;

import dev.isxander.controlify.api.bind.InputBinding;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public final class CustomBindingState {
    private static final Set<InputBinding> active =
        Collections.newSetFromMap(new IdentityHashMap<>());

    private CustomBindingState() {}

    public static void update(
        InputBinding binding, boolean pressed
    ) {
        if (pressed) {
            active.add(binding);
        } else {
            active.remove(binding);
        }
    }

    public static boolean isActive(InputBinding binding) {
        return active.contains(binding);
    }

    public static void clear() {
        active.clear();
    }
}
