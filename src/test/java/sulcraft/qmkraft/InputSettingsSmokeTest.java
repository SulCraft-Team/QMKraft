package sulcraft.qmkraft;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Properties;
import sulcraft.qmkraft.core.settings.InputSettings;
import sulcraft.qmkraft.core.settings.InputSettings.Option;

public final class InputSettingsSmokeTest {
    private static void check(boolean value, String name) {
        if (!value) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) throws IOException {
        var dir = Files.createTempDirectory("qmkraft-settings-test-");
        var file = dir.resolve("settings.json");
        try {
            var props = new Properties();
            var settings = InputSettings.load(file, props);
            check(!settings.get(Option.CROSSHAIR) && settings.get(Option.ADAPTIVE), "Original defaults");
            check(!settings.get(Option.AUTO_EAT) && settings.get(Option.RESUME_MINING), "Automation opt-in and resume default");
            check(settings.get(Option.BUNDLE_FIX),
                "BundleFix defaults on");

            settings.set(Option.BUNDLE_FIX, false);
            check(!InputSettings.load(file, props).get(Option.BUNDLE_FIX),
                "BundleFix disabled preference persisted");

            props.setProperty("qmkraft.bundleFix", "true");
            var bundleLocked = InputSettings.load(file, props);
            check(bundleLocked.get(Option.BUNDLE_FIX)
                && "qmkraft.bundleFix".equals(bundleLocked.lockedBy(Option.BUNDLE_FIX)),
                "BundleFix JVM override");

            props.clear();
            check(!InputSettings.load(file, props).get(Option.BUNDLE_FIX),
                "BundleFix preference restored after override");

            settings.set(Option.BUNDLE_FIX, true);

            check(settings.get(Option.SMART_EATING), "Smart Eating defaults on");
            settings.set(Option.SMART_EATING, false);
            check(!InputSettings.load(file, props).get(Option.SMART_EATING), "Smart Eating preference persisted");
            props.setProperty("qmkraft.smartEating", "true");
            var smartLocked = InputSettings.load(file, props);
            check(smartLocked.get(Option.SMART_EATING)
                && "qmkraft.smartEating".equals(smartLocked.lockedBy(Option.SMART_EATING)), "Smart Eating JVM lock");
            props.clear();
            check(!InputSettings.load(file, props).get(Option.SMART_EATING), "Smart Eating preference restored");
            settings.set(Option.AUTO_EAT, true);
            check(InputSettings.load(file, props).get(Option.AUTO_EAT), "Auto eating preference persisted");
            props.setProperty("qmkraft.autoEat", "false");
            check(!InputSettings.load(file, props).get(Option.AUTO_EAT), "Auto eating can be locked off");
            props.clear();
            settings.set(Option.CROSSHAIR, true);
            check(InputSettings.load(file, props).get(Option.CROSSHAIR), "Preference persisted");
            props.setProperty("sultouch.crosshairGestures", "true");
            props.setProperty("qmkraft.crosshairGestures", "false");
            var locked = InputSettings.load(file, props);
            check(!locked.get(Option.CROSSHAIR) && locked.lockedBy(Option.CROSSHAIR).equals("qmkraft.crosshairGestures"), "Canonical false overrides legacy true and saved true");
            boolean refused = false;
            try { locked.set(Option.CROSSHAIR, true); }
            catch (IOException e) { refused = true; }
            check(refused, "Locked preference cannot be edited");
            locked.set(Option.TRACE, true);
            props.clear();
            var restored = InputSettings.load(file, props);
            check(restored.get(Option.CROSSHAIR) && restored.get(Option.TRACE), "Removing lock restores saved value, unrelated edit preserves it");
            restored.set(Option.CROSSHAIR, false);
            props.setProperty("sultouch.crosshairGestures", "true");
            check(InputSettings.load(file, props).get(Option.CROSSHAIR), "Legacy alias still works");
            props.setProperty("qmkraft.crosshairGestures", "invalid");
            var invalid = InputSettings.load(file, props);
            check(!invalid.get(Option.CROSSHAIR) && invalid.lockedBy(Option.CROSSHAIR) == null, "Invalid canonical value ignored, no lock");
            props.clear();
            Files.writeString(file, "{broken");
            var damaged = InputSettings.load(file, props);
            refused = false;
            try { damaged.set(Option.TRACE, true); }
            catch (IOException e) { refused = true; }
            check(damaged.readOnly() && refused && Files.readString(file).equals("{broken"), "Malformed settings preserved");
            check(sulcraft.qmkraft.core.gesture.FoodPolicy.shouldEat(14, 6, true, true), "Golden carrot at 14 hunger");
            check(!sulcraft.qmkraft.core.gesture.FoodPolicy.shouldEat(15, 6, true, true), "Avoid wasting nutrition");
            check(!sulcraft.qmkraft.core.gesture.FoodPolicy.shouldEat(10, 4, false, true), "Special food excluded");
            check(!sulcraft.qmkraft.core.gesture.FoodPolicy.shouldEat(10, 4, true, false), "Consumption permission respected");
            sulcraft.qmkraft.core.gesture.MiningGesture.update(true);
            long generation = sulcraft.qmkraft.core.gesture.MiningGesture.generation();
            sulcraft.qmkraft.core.gesture.MiningGesture.suspend();
            check(sulcraft.qmkraft.core.gesture.MiningGesture.suspended(), "Mining suspended without losing gesture");
            sulcraft.qmkraft.core.gesture.MiningGesture.finish(generation, true);
            check(!sulcraft.qmkraft.core.gesture.MiningGesture.suspended(), "Mining resumed");
            sulcraft.qmkraft.core.gesture.MiningGesture.finish(generation, false);
            check(sulcraft.qmkraft.core.gesture.MiningGesture.suspended(), "Resume disabled until lift");
            sulcraft.qmkraft.core.gesture.MiningGesture.end();
            sulcraft.qmkraft.core.gesture.MiningGesture.update(true);
            sulcraft.qmkraft.core.gesture.MiningGesture.finish(generation, false);
            check(!sulcraft.qmkraft.core.gesture.MiningGesture.suspended(), "Old gesture cannot suspend new gesture");
            sulcraft.qmkraft.core.gesture.MiningGesture.end();
            check(sulcraft.qmkraft.core.gesture.FoodPolicy.shouldUseFoodGesture(true, 19, 6, true), "Smart Eating never blocks manual eating");
            check(sulcraft.qmkraft.core.gesture.FoodPolicy.shouldUseFoodGesture(false, 19, 6, true), "Smart Eating off permits normal consumption");
            check(sulcraft.qmkraft.core.gesture.FoodPolicy.shouldUseFoodGesture(true, 14, 6, true), "Smart Eating permits efficient consumption");
            check(!sulcraft.qmkraft.core.gesture.FoodPolicy.shouldUseFoodGesture(false, 20, 6, false), "Smart Eating off respects vanilla permission");
            check(sulcraft.qmkraft.core.gesture.FoodPolicy.shouldAutoEat(
                true, 14, 0f, 6, 14.4f, true, true),
                "Smart auto eat retains full nutrition and saturation");

            check(!sulcraft.qmkraft.core.gesture.FoodPolicy.shouldAutoEat(
                true, 14, 8f, 6, 14.4f, true, true),
                "Smart auto eat avoids wasting saturation");

            check(!sulcraft.qmkraft.core.gesture.FoodPolicy.shouldAutoEat(
                true, 19, 0f, 6, 14.4f, true, true),
                "Smart auto eat avoids wasting nutrition");

            check(sulcraft.qmkraft.core.gesture.FoodPolicy.shouldAutoEat(
                false, 19, 0f, 6, 14.4f, true, true),
                "Non-smart auto eat permits partial nutrition");

            check(!sulcraft.qmkraft.core.gesture.FoodPolicy.shouldAutoEat(
                false, 10, 0f, 6, 14.4f, false, true),
                "Automatic eating excludes special food");

            check(!sulcraft.qmkraft.core.gesture.FoodPolicy.shouldAutoEat(
                false, 10, 0f, 6, 14.4f, true, false),
                "Automatic eating respects vanilla permission");

            sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.clear();

            sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.tap("key.use");
            sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.setDown("key.use", true);

            check(sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.consumeClick("key.use"),
                "Native world tap queued");

            check(!sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.consumeClick("key.use"),
                "Native world tap not duplicated");

            check(sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.isDown("key.use"),
                "Native world use remains held");

            sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.setDown("key.attack", true);

            check(sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.consumeClick("key.attack"),
                "Native mining onset queued");

            sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.setDown("key.use", false);

            check(!sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.isDown("key.use")
                && sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.isDown("key.attack"),
                "Native interaction channels independent");

            sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.clear();

            check(!sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.isDown("key.attack")
                && !sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWorldActions.consumeClick("key.attack"),
                "Native world cancellation clears owned input");

            var hudFile = file.resolveSibling("hud-settings.json");
            var hudSettings = InputSettings.load(hudFile, new java.util.Properties());
            var hudActions = new sulcraft.qmkraft.core.settings.SettingsActions(() -> hudSettings);
            check(hudActions.isAvailable("smart_eating") && hudActions.isActive("smart_eating"), "HUD reads Smart Eating default");
            hudActions.execute("smart_eating");
            check(!hudActions.isActive("smart_eating") && !InputSettings.load(hudFile, new java.util.Properties()).get(Option.SMART_EATING), "HUD toggle persists");
            hudActions.execute("smart_eating");
            check(hudActions.isActive("smart_eating"), "HUD toggle restores ON");
            var hudProps = new java.util.Properties();
            hudProps.setProperty("qmkraft.smartEating", "false");
            var hudLocked = InputSettings.load(hudFile, hudProps);
            var lockedActions = new sulcraft.qmkraft.core.settings.SettingsActions(() -> hudLocked);
            lockedActions.execute("smart_eating");
            check(!lockedActions.isAvailable("smart_eating") && !lockedActions.isActive("smart_eating"), "HUD respects JVM lock");
            check(!hudActions.supports("gestureTrace"), "HUD settings action whitelist");
            NativeGestureSmokeTest.run();
            System.out.println("ALL INPUT SETTINGS TESTS PASSED");
        } finally {
            Files.deleteIfExists(file.resolveSibling("hud-settings.json"));
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir);
        }
    }
}
