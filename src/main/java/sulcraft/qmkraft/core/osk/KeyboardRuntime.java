package sulcraft.qmkraft.core.osk;

import java.util.ServiceLoader;
import java.util.ServiceConfigurationError;
import java.util.Optional;
import java.io.IOException;

public final class KeyboardRuntime {
    private static KeyboardProvider provider;
    private static boolean initialized;

    private KeyboardRuntime() {}

    public static synchronized boolean available() {
        if (!initialized) {
            initialized = true;

            try {
                provider = ServiceLoader
                    .load(KeyboardProvider.class)
                    .findFirst().orElse(null);
            } catch (ServiceConfigurationError | LinkageError error) {
                provider = null;
            }
        }

        return provider != null;
    }

    public static synchronized Optional<KeyboardLayout> load(
            String id) throws IOException {
        if (!available())
            return Optional.empty();

        return Optional.of(provider.load(id));
    }
}
