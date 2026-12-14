package sulcraft.qmkraft.core.diagnostics;

import java.io.IOException;
import java.nio.file.Path;

/** Optional sink. No Fabric, Minecraft, SDL, or implementation dependency. */
public interface DiagnosticProvider {
    enum Level { INFO, WARN, ERROR, DEBUG }
    enum Category {
        GENERAL, COMPATIBILITY, INPUTPACKS, SETTINGS, INPUT
    }

    default void flush() throws IOException {}

    default void close() throws IOException {}

    default boolean healthy() {
        return true;
    }

    void open(Path gameDirectory) throws IOException;
    void write(Level level, Category category, String message) throws IOException;
}
