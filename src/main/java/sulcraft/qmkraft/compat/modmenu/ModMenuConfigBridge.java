package sulcraft.qmkraft.compat.modmenu;

import com.terraformersmc.modmenu.ModMenu;
import net.minecraft.client.gui.screens.Screen;

final class ModMenuConfigBridge {

    private ModMenuConfigBridge() {}

    static boolean hasConfig(String id) {
        return ModMenu.hasConfigScreen(id);
    }

    static Screen create(String id, Screen parent) {
        return ModMenu.getConfigScreen(id, parent);
    }
}
