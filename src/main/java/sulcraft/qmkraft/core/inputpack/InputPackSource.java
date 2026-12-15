package sulcraft.qmkraft.core.inputpack;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.zip.ZipFile;

public record InputPackSource(Path path, Kind kind) {

    public enum Kind {
        DIRECTORY,
        ZIP,
        LEGACY_JSON,
        BUNDLED
    }

    public boolean editable() {
        return kind != Kind.ZIP && kind != Kind.BUNDLED;
    }

    public byte[] read(String name, int limit)
        throws IOException {

        // Only explicitly supported root-level files.
        if (!name.equals("pack.json")
            && !name.equals("profile.json")
            && !name.equals("pack.png")
            && !name.equals("README.md")) {
            throw new IOException("Unsupported pack entry");
        }

        return switch (kind) {
            case DIRECTORY -> readFile(
                path.resolve(name), limit
            );

            case LEGACY_JSON -> name.equals("profile.json")
                ? readFile(path, limit)
                : null;

            case ZIP -> readZip(name, limit);
            case BUNDLED -> FactoryInputPack.read(name, limit);
        };
    }

    private static byte[] readFile(Path file, int limit)
        throws IOException {

        if (Files.notExists(file, LinkOption.NOFOLLOW_LINKS)) {
            return null;
        }

        if (!Files.isRegularFile(
                file, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Invalid pack file: " + file);
        }

        try (var input = Files.newInputStream(
                file, LinkOption.NOFOLLOW_LINKS)) {
            return boundedRead(input, limit);
        }
    }

    private byte[] readZip(String name, int limit)
        throws IOException {

        if (!Files.isRegularFile(
                path, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Invalid ZIP source");
        }

        try (var zip = new ZipFile(path.toFile())) {
            var entry = zip.getEntry(name);

            if (entry == null) return null;

            if (entry.isDirectory()
                || entry.getSize() > limit) {
                throw new IOException(
                    "Invalid ZIP entry: " + name
                );
            }

            try (var input = zip.getInputStream(entry)) {
                return boundedRead(input, limit);
            }
        }
    }

    private static byte[] boundedRead(
        InputStream input, int limit
    ) throws IOException {

        byte[] bytes = input.readNBytes(limit + 1);

        if (bytes.length > limit) {
            throw new IOException("Pack entry exceeds size limit");
        }

        return bytes;
    }
}
