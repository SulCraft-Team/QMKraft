package sulcraft.qmkraft.compat.minecraft.v26_3.layout;

import net.minecraft.client.gui.screens.Screen;
import sulcraft.qmkraft.core.layout.AdaptivePlacement.Rect;

public interface CloseScreenProvider {

    Rect geometry(Screen screen);

    void close(Screen screen);
}
