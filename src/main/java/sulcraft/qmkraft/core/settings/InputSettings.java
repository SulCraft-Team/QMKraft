package sulcraft.qmkraft.core.settings;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

/** Player preferences and read-only launch overrides. No Minecraft dependency. */
public final class InputSettings {
    public enum Option {
        WORLD_GESTURES("worldGestures", "World interaction gestures",
            "Interact with the world using touch gestures. Disable to use dedicated controls.", true),
        CROSSHAIR("crosshairGestures", "Crosshair targeting",
            "Interact at the crosshair in Joystick & Tap to Interact mode.", false),
        ADAPTIVE("adaptiveGestures", "Adaptive gestures",
            "Choose tap and hold from held items. Requires crosshair targeting.", true),
        MINING_DRAG("miningDrag", "Mining camera movement",
            "Move the camera while mining. Requires crosshair targeting.", true),
        SMART_EATING("smartEating", "Smart Eating",
            "Automatically eat only when full nutrition and saturation fit. Never restrict manual eating.", true),
        AUTO_EAT("autoEat", "Automatic offhand eating",
            "Automatically eat ordinary offhand food during gameplay. Pause and optionally resume touch mining.", false),
        RESUME_MINING("resumeMining", "Resume mining after eating",
            "Resume the held mining gesture after automatic eating. Otherwise lift and hold again.", true),
        FIXED_GRID("fixedGeneratedGrid", "Fixed generated grid",
            "Use equal-sized buttons in the generated Mods and Configs menus.", false),
        BUNDLE_FIX("bundleFix", "BundleFix",
            "Interactive bundles. Disable if using other bundle mods until compatibility is officially tested and supported.", true),
        AUTOMATIC_HUD("automaticHud", "Automatic HUD switching",
            "Switch gameplay controls according to input activity.", true),
        CONTROLLER_TO_DECK("controllerToDeck", "Controller switches to Deck",
            "Use Stream Deck mode on fresh controller activity.", true),
        KEYBOARD_TO_DECK("keyboardToDeck", "Keyboard and mouse switch to Deck",
            "Use Stream Deck mode on physical keyboard or mouse activity.", true),
        WORLD_TOUCH_TO_FULL("worldTouchToFull", "Touch restores gameplay",
            "Restore touchscreen gameplay when touching an empty world area.", true),
        CONSUME_RESTORE_TOUCH("consumeRestoreTouch", "Consume restoring touch",
            "Prevent the restoring touch from interacting with the world.", true),
        STREAM_DECK("streamDeckMode", "Stream Deck mode",
            "Keep custom action buttons available while disabling touchscreen gameplay controls.", false),
        HIDE_ALL("hideAllControls", "Hide all QMKraft controls",
            "Override HUD visibility and restore the previous mode when disabled.", false),
        TRACE("gestureTrace", "Gesture diagnostics",
            "Log held items and adaptive gesture decisions for debugging.", false);

        public final String key, label, description;
        public final boolean defaultValue;

        Option(String key, String label, String description, boolean defaultValue) {
            this.key = key;
            this.label = label;
            this.description = description;
            this.defaultValue = defaultValue;
        }

        public String property() { return "qmkraft." + key; }
    }

    private record Lock(String property, boolean value) {}
    private static final Gson GSON = new GsonBuilder()
        .setStrictness(Strictness.STRICT).setPrettyPrinting().create();
    private static volatile InputSettings current = load(null, System.getProperties());

    private final Path file;
    private final Map<Option, Lock> locks = new EnumMap<>(Option.class);
    private volatile JsonObject saved = new JsonObject();
    private boolean readOnly;

    private InputSettings(Path file, Properties properties) {
        this.file = file;
        for (Option option : Option.values()) {
            String key = option.property();
            String value = properties.getProperty(key);
            if (value == null && option == Option.CROSSHAIR) {
                key = "sultouch.crosshairGestures";
                value = properties.getProperty(key);
            }
            if (value == null) continue;
            if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
                locks.put(option, new Lock(key, Boolean.parseBoolean(value)));
            } else {
                Diagnostics.error(Category.SETTINGS, "[QMKraft] Ignoring invalid boolean launch option: " + key);
            }
        }
    }

    public static InputSettings current() { return current; }

    public static void initialize(Path configDir) {
        current = load(configDir.resolve("settings.json"), System.getProperties());
    }

    public static InputSettings load(Path file, Properties properties) {
        var settings = new InputSettings(file, properties);
        if (file == null || Files.notExists(file)) return settings;
        try {
            if (Files.size(file) > 65536) throw new IOException("Settings file too large");
            var json = GSON.fromJson(Files.readString(file), JsonObject.class);
            if (json == null) throw new IOException("Empty settings file");
            for (Option option : Option.values()) {
                if (!json.has(option.key)) continue;
                var value = json.get(option.key);
                if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
                    throw new IOException("Invalid boolean setting: " + option.key);
                }
            }
            settings.saved = json;
        } catch (IOException | RuntimeException e) {
            settings.readOnly = true;
            Diagnostics.error(Category.SETTINGS, "[QMKraft] Settings not loaded; original preserved: " + e.getMessage());
        }
        return settings;
    }

    public boolean get(Option option) {
        var lock = locks.get(option);
        if (lock != null) return lock.value();
        var value = saved.get(option.key);
        return value == null ? option.defaultValue : value.getAsBoolean();
    }

    public String lockedBy(Option option) {
        var lock = locks.get(option);
        return lock == null ? null : lock.property();
    }

    public boolean readOnly() { return readOnly; }

    public synchronized void set(Option option, boolean value) throws IOException {
        if (lockedBy(option) != null) throw new IOException("Setting locked by JVM argument");
        if (readOnly || file == null) throw new IOException("Settings file is read-only");
        var next = saved.deepCopy();
        next.addProperty(option.key, value);
        Files.createDirectories(file.getParent());
        var temp = Files.createTempFile(file.getParent(), ".settings-", ".tmp");
        try {
            Files.writeString(temp, GSON.toJson(next) + "\n");
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING);
            saved = next;
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
