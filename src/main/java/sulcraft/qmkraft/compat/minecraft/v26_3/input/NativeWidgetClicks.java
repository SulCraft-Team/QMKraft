package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import java.util.HashMap;
import java.util.Map;

public final class NativeWidgetClicks {

    private static final Map<String, Integer> pending =
        new HashMap<>();

    private NativeWidgetClicks() {}

    public static void tap(String key) {
        pending.merge(key, 1, Integer::sum);
    }

    public static boolean consume(String key) {
        int count = pending.getOrDefault(key, 0);

        if (count <= 0)
            return false;

        if (count == 1)
            pending.remove(key);
        else
            pending.put(key, count - 1);

        return true;
    }

    public static void clear() {
        pending.clear();
    }
}
