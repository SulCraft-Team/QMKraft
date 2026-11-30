package sulcraft.qmkraft.compat.modmenu;

import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;

import sulcraft.qmkraft.QMKraft;
import sulcraft.qmkraft.gui.QMKraftOptionsScreen;

public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new QMKraftOptionsScreen(
            parent,
            QMKraft.profiles()
        );
    }
}
