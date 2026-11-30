package sulcraft.qmkraft.core.audio;

public record WidgetSound(
    String id,
    Float pitch,
    Float volume
) {
    public WidgetSound {
        if (id == null || id.length() > 256 ||
                !id.matches("[a-z0-9_.-]+:[a-z0-9/._-]+")) {
            throw new IllegalArgumentException("Invalid sound ID");
        }

        if (pitch != null && (!Float.isFinite(pitch)
                || pitch < 0.5f || pitch > 2.0f)) {
            throw new IllegalArgumentException("Invalid sound pitch");
        }

        if (volume != null && (!Float.isFinite(volume)
                || volume < 0.0f || volume > 1.0f)) {
            throw new IllegalArgumentException("Invalid sound volume");
        }
    }

    public float effectivePitch() {
        return pitch == null ? 1.0f : pitch;
    }

    public float effectiveVolume() {
        return volume == null ? 1.0f : volume;
    }
}
