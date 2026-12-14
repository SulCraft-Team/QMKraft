package sulcraft.qmkraft.compat.minecraft.v26_3.audio;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

public final class KeyboardFeedbackAudio {

    private static boolean failed;

    private KeyboardFeedbackAudio() {}

    private static float setting(
            String name, float fallback,
            float min, float max) {

        try {
            float value = Float.parseFloat(
                System.getProperty(name, String.valueOf(fallback))
            );

            if (Float.isFinite(value))
                return Math.max(min, Math.min(max, value));

        } catch (NumberFormatException ignored) {}

        return fallback;
    }

    public static void click(String action, String text) {
        if (failed || !Boolean.parseBoolean(
                System.getProperty(
                    "qmkraft.oskAudio", "true"
                )))
            return;

        try {
            float volume = setting(
                "qmkraft.oskVolume", 0.20f, 0, 1
            );

            float defaultPitch = 1.50f;

            if ("ENTER".equals(action))
                defaultPitch = 1.0f;
            else if ("BACKSPACE".equals(action)
                    || "DELETE".equals(action))
                defaultPitch = 1.20f;
            else if (" ".equals(text))
                defaultPitch = 1.30f;

            float pitch = setting(
                "qmkraft.oskPitch", defaultPitch, 0.5f, 2
            );

            if (volume == 0)
                return;

            Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(
                    ("ENTER".equals(action)
                        ? SoundEvents.DISPENSER_DISPENSE
                        : SoundEvents.DISPENSER_FAIL),
                    pitch,
                    volume
                )
            );

        } catch (Exception | LinkageError error) {
            failed = true;

            Diagnostics.warn(
                Category.COMPATIBILITY,
                "OSK audio unavailable",
                error
            );
        }
    }
}
