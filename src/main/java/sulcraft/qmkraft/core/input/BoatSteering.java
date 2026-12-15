package sulcraft.qmkraft.core.input;

/**
 * Vehicle-specific steering policy.
 * Independent of Minecraft, SDL and controller providers.
 */
public final class BoatSteering {

    private final double enter;
    private final double exit;
    private final boolean enabled;

    private int direction;

    public BoatSteering() {
        this(
            option("qmkraft.boatSteerEnterDegrees", 45),
            option("qmkraft.boatSteerExitDegrees", 37),
            !"false".equalsIgnoreCase(
                System.getProperty(
                    "qmkraft.boatSteeringAssist", "true"
                )
            )
        );
    }

    public BoatSteering(double enter, double exit,
                        boolean enabled) {

        this.enter = Double.isFinite(enter)
            ? Math.max(0, Math.min(80, enter))
            : 45;

        this.exit = Double.isFinite(exit)
            ? Math.max(0, Math.min(this.enter, exit))
            : Math.min(this.enter, 37);

        this.enabled = enabled;
    }

    private static double option(String key, double fallback) {
        try {
            double value = Double.parseDouble(
                System.getProperty(key, Double.toString(fallback))
            );

            return Double.isFinite(value)
                ? value : fallback;

        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public float filter(float lateral, float forward) {

        if (!Float.isFinite(lateral)
                || !Float.isFinite(forward)) {
            reset();
            return 0;
        }

        if (!enabled) return lateral;

        if (Math.abs(lateral) <= 0.001f) {
            reset();
            return 0;
        }

        int requested = lateral > 0 ? 1 : -1;

        double angle = Math.toDegrees(
            Math.atan2(
                Math.abs(lateral),
                Math.abs(forward)
            )
        );

        double threshold =
            direction == requested ? exit : enter;

        if (angle >= threshold) {
            direction = requested;
            return lateral;
        }

        reset();
        return 0;
    }

    public void reset() {
        direction = 0;
    }
}
