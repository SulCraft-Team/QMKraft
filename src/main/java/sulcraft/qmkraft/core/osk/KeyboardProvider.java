package sulcraft.qmkraft.core.osk;

import java.io.IOException;

public interface KeyboardProvider {
    KeyboardLayout load(String id) throws IOException;
}
