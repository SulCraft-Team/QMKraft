package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;

import sulcraft.qmkraft.core.input.BindingBackend;
import sulcraft.qmkraft.compat.minecraft.v26_3.mixin.KeyMappingAccessor;

public final class NativeBindingBackend
        implements BindingBackend {

    private static final Map<String, String> ALIASES =
        Map.ofEntries(
            Map.entry("controlify:attack", "key.attack"),
            Map.entry("controlify:use", "key.use"),
            Map.entry("controlify:jump", "key.jump"),
            Map.entry("controlify:sneak", "key.sneak"),
            Map.entry("controlify:sprint", "key.sprint"),
            Map.entry("controlify:drop", "key.drop"),
            Map.entry("controlify:inventory", "key.inventory"),
            Map.entry("controlify:pick_block", "key.pickItem"),
            Map.entry("controlify:swap_hands", "key.swapOffhand"),
            Map.entry("controlify:change_perspective",
                      "key.togglePerspective")
        );

    @Override
    public boolean ready() {
        var mc = Minecraft.getInstance();

        return mc.player != null && mc.options != null;
    }

    private KeyMapping resolve(String action) {
        var mc = Minecraft.getInstance();

        if (mc.options == null) return null;

        String name = ALIASES.getOrDefault(action, action);

        if (name.startsWith("keybinding:")) {
            name = name.substring("keybinding:".length());
        }

        if (name.startsWith("controlify_modded:")) {
            name = name.substring("controlify_modded:".length());
        }

        return KeyMapping.get(name);
    }

    public String keyName(String action) {
        KeyMapping key = resolve(action);
        return key == null ? null : key.getName();
    }

    @Override
    public boolean supports(String action) {
        return resolve(action) != null;
    }

    @Override
    public boolean tap(String action) {
        if (!ready()) return false;
        if (Minecraft.getInstance().gui.screen() != null) return false;

        KeyMapping key = resolve(action);

        if (key == null) return false;

        if (NativeWidgetRouting.enabled()) {
            NativeWidgetClicks.tap(key.getName());
            return true;
        }

        var access = (KeyMappingAccessor) (Object) key;

        access.qmkraft$setClickCount(
            access.qmkraft$getClickCount() + 1
        );

        return true;
    }

    @Override
    public boolean gestureTap(String action) {
        return tap(action);
    }
}
