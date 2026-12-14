package sulcraft.qmkraft.compat.minecraft.v26_3.input;

public final class CameraBoundary {
    private static long epoch;

    private CameraBoundary() {}

    public static long epoch() {
        return epoch;
    }

    public static void advance() {
        epoch++;
    }
}
