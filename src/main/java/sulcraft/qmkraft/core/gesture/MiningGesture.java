package sulcraft.qmkraft.core.gesture;

/** A world-mining gesture and its temporary output suspension. Client thread only. */
public final class MiningGesture {
    private static boolean active;
    private static boolean suspended;
    private static long generation;
    private MiningGesture() {}

    public static void update(boolean mining) {
        if (!mining) { end(); return; }
        if (!active) {
            active = true;
            suspended = false;
            generation++;
        }
    }
    public static void end() { active = false; suspended = false; }
    public static boolean active() { return active; }
    public static boolean suspended() { return active && suspended; }
    public static long generation() { return generation; }
    public static void suspend() { if (active) suspended = true; }
    public static void finish(long ownerGeneration, boolean resume) {
        if (active && generation == ownerGeneration) suspended = !resume;
    }
}
