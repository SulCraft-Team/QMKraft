package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.settings.SettingsActions;

public final class HudModeKeys {

    private static KeyMapping gameplay;
    private static KeyMapping hud;

    private static final SettingsActions ACTIONS =
        new SettingsActions();

    private HudModeKeys() {}

    public static void register() {
        if (gameplay != null)
            return;

        var category = KeyMapping.Category.register(
            Identifier.parse("qmkraft:controls")
        );

        gameplay = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                "key.qmkraft.toggle_gameplay_controls",
                InputConstants.UNKNOWN.getValue(),
                category
            )
        );

        hud = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                "key.qmkraft.toggle_hud",
                InputConstants.UNKNOWN.getValue(),
                category
            )
        );
    }

    public static void update() {
        if (gameplay == null || hud == null)
            return;

        var mc = Minecraft.getInstance();

        if (mc.player == null || mc.gui.screen() != null)
            return;

        while (gameplay.consumeClick())
            ACTIONS.execute("toggle_gameplay_controls");

        while (hud.consumeClick())
            ACTIONS.execute("toggle_hud");
    }
}
