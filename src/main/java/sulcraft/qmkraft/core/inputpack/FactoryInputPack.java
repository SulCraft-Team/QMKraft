package sulcraft.qmkraft.core.inputpack;

import java.io.IOException;
import java.nio.file.Path;
import java.util.zip.ZipInputStream;

/** Loader-neutral, read-only resource. Never extracts into a user's packs. */
public final class FactoryInputPack {
    public static final String ID = "qmkraft-default";
    public static final String RESOURCE = "/inputpacks/qmkraft-default.zip";

    private FactoryInputPack() {}

    static InputPackSource source(Path directory) {
        // Logical identifier for UI/cache only; never opened as a disk file.
        return new InputPackSource(
            directory.resolve(".qmkraft-bundled-default.zip"),
            InputPackSource.Kind.BUNDLED
        );
    }

    static byte[] read(String name, int limit) throws IOException {
        var stream = FactoryInputPack.class.getResourceAsStream(RESOURCE);
        if (stream == null)
            throw new IOException("Bundled factory inputpack missing");

        try (var zip = new ZipInputStream(stream)) {
            for (var entry = zip.getNextEntry(); entry != null;
                    entry = zip.getNextEntry()) {
                if (!entry.getName().equals(name)) continue;
                if (entry.isDirectory() || entry.getSize() > limit)
                    throw new IOException("Invalid factory entry: " + name);

                byte[] bytes = zip.readNBytes(limit + 1);
                if (bytes.length > limit)
                    throw new IOException("Factory entry exceeds limit: " + name);
                return bytes;
            }
        }
        return null;
    }
}
