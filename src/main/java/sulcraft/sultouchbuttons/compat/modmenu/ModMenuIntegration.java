package sulcraft.sultouchbuttons.compat.modmenu;

import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;

import sulcraft.sultouchbuttons.SulTouchButtons;
import sulcraft.sultouchbuttons.gui.ProfileScreen;

public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new ProfileScreen(
            parent,
            SulTouchButtons.profiles()
        );
    }
}
