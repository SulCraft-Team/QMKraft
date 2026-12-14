package sulcraft.qmkraft.core.osk;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import sulcraft.qmkraft.components.osk.LayoutLoader;

public final class KeyboardSmokeTest {
    private static final class Host implements KeyboardHost {
        final StringBuilder text = new StringBuilder();
        boolean available = true;
        Action lastAction;
        boolean lastShift;

        public boolean available() {
            return available;
        }

        public boolean insertText(String value) {
            text.append(value);
            return true;
        }

        public boolean perform(Action action, boolean shift) {
            lastAction = action;
            lastShift = shift;
            return true;
        }
    }

    private static void check(boolean pass, String label) {
        if (!pass)
            throw new AssertionError(label);

        System.out.println("PASS: " + label);
    }

    private static KeyboardLayout.Key key(
            KeyboardLayout layout, String label) {
        return layout.rows().stream()
            .flatMap(java.util.Collection::stream)
            .filter(k -> k.label().equals(label))
            .findFirst().orElseThrow();
    }

    private static void reject(String json, String label)
            throws Exception {
        try {
            LayoutLoader.load(new ByteArrayInputStream(
                json.getBytes(StandardCharsets.UTF_8)));
            throw new AssertionError("Accepted: " + label);
        } catch (IOException expected) {
            check(true, label);
        }
    }

    public static void main(String[] args) throws Exception {
        var layout = LayoutLoader.bundled("en-US");
        var state = new KeyboardState();
        var host = new Host();

        check(layout.rows().size() == 6, "Bundled OSK loaded");

        state.press(key(layout, "a"), host);
        state.press(key(layout, "Shift"), host);
        state.press(key(layout, "b"), host);
        state.press(key(layout, "c"), host);

        check(host.text.toString().equals("aBc"),
            "One-shot shift");

        state.press(key(layout, "Caps"), host);
        state.press(key(layout, "d"), host);
        state.press(key(layout, "Shift"), host);
        state.press(key(layout, "e"), host);
        state.press(key(layout, "1"), host);

        check(host.text.toString().equals("aBcDe1"),
            "Caps Lock and Shift interaction");

        state.press(key(layout, "Shift"), host);
        state.press(key(layout, "1"), host);

        check(host.text.toString().endsWith("1!"),
            "Shifted punctuation");

        state.press(key(layout, "Shift"), host);
        state.press(key(layout, "Left"), host);

        check(host.lastAction == KeyboardHost.Action.LEFT
            && host.lastShift, "Shift selection");

        state.reset();
        check(!state.shift() && !state.caps(),
            "Keyboard state reset");

        host.available = false;

        check(!state.press(key(layout, "a"), host),
            "Unavailable host rejects input");

        reject("{}", "Missing layout fields rejected");
        reject("null", "Null layout rejected");

        var gson = new com.google.gson.Gson();
        var valid = gson.toJsonTree(layout).getAsJsonObject();

        var wrongSchema = valid.deepCopy();
        wrongSchema.addProperty("schemaVersion", 999);

        reject(gson.toJson(wrongSchema),
            "Unsupported schema rejected");

        var wrongAction = valid.deepCopy();

        wrongAction.getAsJsonArray("rows")
            .get(0).getAsJsonArray()
            .get(10).getAsJsonObject()
            .addProperty("action", "INVALID");

        reject(gson.toJson(wrongAction),
            "Unknown action rejected");

        var wrongWidth = valid.deepCopy();

        wrongWidth.getAsJsonArray("rows")
            .get(0).getAsJsonArray()
            .get(0).getAsJsonObject()
            .addProperty("width", -1);

        reject(gson.toJson(wrongWidth),
            "Invalid key width rejected");

        reject(" ".repeat(128 * 1024 + 1),
            "Oversized layout rejected");


        check(KeyboardRuntime.available(),
            "Embedded keyboard provider discovered");

        check(KeyboardRuntime.load("en-US").isPresent(),
            "Keyboard loaded through provider");

        check(
            sulcraft.qmkraft.core.viewport.GuiViewport
                .upwardOffset(false, 190, 120, 4) == 0,
            "Closed keyboard leaves GUI unchanged");

        check(
            sulcraft.qmkraft.core.viewport.GuiViewport
                .upwardOffset(true, 80, 120, 4) == 0,
            "Unobstructed field leaves GUI unchanged");

        int offset =
            sulcraft.qmkraft.core.viewport.GuiViewport
                .upwardOffset(true, 190, 120, 4);

        check(offset == 74,
            "Obstructed field receives minimal displacement");

        double screenY =
            sulcraft.qmkraft.core.viewport.GuiViewport
                .toScreenY(180, offset);

        check(screenY == 106,
            "Content coordinates translated upward");

        check(
            sulcraft.qmkraft.core.viewport.GuiViewport
                .toContentY(screenY, offset) == 180,
            "Input coordinates correctly reversed");

        var feedback =
            new sulcraft.qmkraft.core.input.InputFeedback<String>(
                120_000_000L
            );

        feedback.press("A", 0);

        check(feedback.active("A", 0),
            "Immediate key feedback");

        feedback.press("B", 50_000_000L);

        check(feedback.active("A", 100_000_000L)
                && feedback.active("B", 100_000_000L),
            "Rapid typing preserves separate highlights");

        check(!feedback.active("A", 120_000_000L)
                && feedback.active("B", 120_000_000L),
            "Feedback expires independently after 120 ms");

        feedback.clear();

        check(!feedback.active("B", 120_000_000L),
            "Screen change clears feedback");

        System.out.println("ALL OSK TESTS PASSED");
    }
}
