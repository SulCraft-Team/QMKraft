package sulcraft.qmkraft.components.osk;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import sulcraft.qmkraft.core.osk.KeyboardHost;
import sulcraft.qmkraft.core.osk.KeyboardLayout;

public final class LayoutLoader {
    private static final int MAX_BYTES = 128 * 1024;

    private LayoutLoader() {}

    public static KeyboardLayout bundled(String id)
            throws IOException {
        if (id == null || !id.matches("[A-Za-z0-9_-]{1,64}"))
            throw new IOException("Invalid keyboard layout ID");

        try (InputStream input = LayoutLoader.class
                .getResourceAsStream("/keyboards/" + id + ".json")) {
            if (input == null)
                throw new IOException("Keyboard layout not found: " + id);

            KeyboardLayout layout = load(input);

            if (!id.equals(layout.id()))
                throw new IOException("Keyboard layout ID mismatch");

            return layout;
        }
    }

    public static KeyboardLayout load(InputStream input)
            throws IOException {
        byte[] bytes = input.readNBytes(MAX_BYTES + 1);

        if (bytes.length > MAX_BYTES)
            throw new IOException("Keyboard layout too large");

        try {
            return validate(new Gson().fromJson(
                new String(bytes, StandardCharsets.UTF_8),
                KeyboardLayout.class
            ));
        } catch (RuntimeException error) {
            throw new IOException("Invalid keyboard layout", error);
        }
    }

    private static KeyboardLayout validate(KeyboardLayout layout) {
        require(layout != null, "Missing layout");
        require(layout.schemaVersion() == 1, "Unsupported schema");

        require(layout.id() != null
            && layout.id().matches("[A-Za-z0-9_-]{1,64}"),
            "Invalid ID");

        require(layout.name() != null
            && !layout.name().isBlank()
            && layout.name().length() <= 128,
            "Invalid name");

        require(layout.rows() != null
            && !layout.rows().isEmpty()
            && layout.rows().size() <= 12,
            "Invalid rows");

        List<List<KeyboardLayout.Key>> rows = new ArrayList<>();

        for (var row : layout.rows()) {
            require(row != null && !row.isEmpty()
                && row.size() <= 32, "Invalid row");

            for (var key : row) {
                require(key != null, "Missing key");

                require(key.label() != null
                    && !key.label().isBlank()
                    && key.label().length() <= 32,
                    "Invalid key label");

                require(Float.isFinite(key.width())
                    && key.width() >= 0.25f
                    && key.width() <= 16,
                    "Invalid key width");

                require((key.text() == null)
                    != (key.action() == null),
                    "Key must define text or action");

                if (key.text() != null) {
                    require(!key.text().isEmpty()
                        && key.text().length() <= 32,
                        "Invalid key text");
                }

                if (key.shifted() != null) {
                    require(key.text() != null
                        && !key.shifted().isEmpty()
                        && key.shifted().length() <= 32,
                        "Invalid shifted text");
                }

                if (key.action() != null
                        && !key.action().equals("SHIFT")
                        && !key.action().equals("CAPS")
                        && !key.action().equals("CTRL")
                        && !key.action().equals("ALT")) {
                    KeyboardHost.Action.valueOf(key.action());
                }
            }

            rows.add(List.copyOf(row));
        }

        return new KeyboardLayout(
            layout.schemaVersion(),
            layout.id(),
            layout.name(),
            List.copyOf(rows)
        );
    }

    private static void require(boolean valid, String message) {
        if (!valid)
            throw new IllegalArgumentException(message);
    }
}
