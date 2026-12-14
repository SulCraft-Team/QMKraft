package sulcraft.qmkraft.components.osk;

import java.io.IOException;

import sulcraft.qmkraft.core.osk.KeyboardLayout;
import sulcraft.qmkraft.core.osk.KeyboardProvider;

public final class EmbeddedKeyboardProvider
        implements KeyboardProvider {

    @Override
    public KeyboardLayout load(String id) throws IOException {
        return LayoutLoader.bundled(id);
    }
}
