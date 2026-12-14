package sulcraft.qmkraft.compat.minecraft.v26_3.audio;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import sulcraft.qmkraft.core.audio.WidgetSound;

public final class MinecraftWidgetAudio {
    private MinecraftWidgetAudio() {}

    public static void play(WidgetSound sound) {
        if (sound == null || sound.effectiveVolume() == 0) return;

        try {
            var manager = Minecraft.getInstance().getSoundManager();
            var id = Identifier.parse(sound.id());

            if (manager.getSoundEvent(id) == null) return;

            manager.play(SimpleSoundInstance.forUI(
                SoundEvent.createVariableRangeEvent(id),
                sound.effectivePitch(),
                sound.effectiveVolume()
            ));
        } catch (RuntimeException error) {
            sulcraft.qmkraft.core.diagnostics.Diagnostics.warn(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUTPACKS, "[QMKraft] Could not play sound: " + sound.id(), error);
        }
    }
}
