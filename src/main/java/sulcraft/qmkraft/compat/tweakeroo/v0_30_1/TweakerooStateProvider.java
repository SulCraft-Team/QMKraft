package sulcraft.qmkraft.compat.tweakeroo.v0_30_1;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.function.BooleanSupplier;

import sulcraft.qmkraft.core.state.FeatureState;
import sulcraft.qmkraft.core.state.StateProvider;

public final class TweakerooStateProvider implements StateProvider {

    private final HashMap<String, BooleanSupplier> readers =
        new HashMap<>();

    public TweakerooStateProvider() throws ReflectiveOperationException {
        var features = Class.forName(
            "fi.dy.masa.tweakeroo.config.FeatureToggle"
        );

        var getter = features.getMethod("getBooleanValue");

        for (Object feature : features.getEnumConstants()) {
            String name = ((Enum<?>) feature).name();

            if (!name.startsWith("TWEAK_")) continue;

            readers.put(
                "feature/" + name.substring(6).toLowerCase(Locale.ROOT),
                () -> invokeBoolean(getter, feature)
            );
        }

        registerModifier("rotation", "FLEXIBLE_BLOCK_PLACEMENT_ROTATION");
        registerModifier("offset", "FLEXIBLE_BLOCK_PLACEMENT_OFFSET");
        registerModifier("adjacent", "FLEXIBLE_BLOCK_PLACEMENT_ADJACENT");
        registerModifier("into", "ACCURATE_BLOCK_PLACEMENT_IN");
        registerModifier("reverse", "ACCURATE_BLOCK_PLACEMENT_REVERSE");
    }

    private void registerModifier(String id, String field)
            throws ReflectiveOperationException {

        var hotkeys = Class.forName(
            "fi.dy.masa.tweakeroo.config.Hotkeys"
        );

        var configHotkey = Class.forName(
            "fi.dy.masa.malilib.config.options.ConfigHotkey"
        );

        var keybind = Class.forName(
            "fi.dy.masa.malilib.hotkeys.IKeybind"
        );

        Object hotkey = hotkeys.getField(field).get(null);
        Method getKeybind = configHotkey.getMethod("getKeybind");
        Method isHeld = keybind.getMethod("isKeybindHeld");

        readers.put("modifier/" + id, () -> {
            try {
                Object current = getKeybind.invoke(hotkey);
                return invokeBoolean(isHeld, current);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    private static boolean invokeBoolean(Method method, Object target) {
        try {
            return (Boolean) method.invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public FeatureState read(String id) {
        var reader = readers.get(id);

        return reader == null
            ? FeatureState.UNAVAILABLE
            : FeatureState.of(reader.getAsBoolean());
    }
}
