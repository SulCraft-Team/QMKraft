package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3;

import dev.isxander.controlify.bindings.KeyMappingHandle;
import net.minecraft.client.KeyMapping;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public final class CustomKeyCleanup {
    private static final Set<KeyMapping> owned =
        Collections.newSetFromMap(new IdentityHashMap<>());

    private CustomKeyCleanup() {}

    public static void pressed(KeyMapping key) {
        owned.add(key);
    }

    public static void released(KeyMapping key) {
        owned.remove(key);
    }

    public static void releaseAll() {
        for (var key : owned) {
            ((KeyMappingHandle) key)
                .controlify$setPressed(false);
        }

        owned.clear();
        CustomBindingState.clear();
    }
}
