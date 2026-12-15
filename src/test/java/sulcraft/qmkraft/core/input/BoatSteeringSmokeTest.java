package sulcraft.qmkraft.core.input;

public final class BoatSteeringSmokeTest {

    private static void check(boolean pass, String label) {
        if (!pass) throw new AssertionError(label);
        System.out.println("PASS: " + label);
    }

    private static float lateral(double degrees) {
        return (float) Math.tan(Math.toRadians(degrees));
    }

    public static void main(String[] args) {

        var steering = new BoatSteering(30, 22, true);

        check(steering.filter(lateral(10), 1) == 0,
            "Small forward deviation ignored");

        check(steering.filter(lateral(29), 1) == 0,
            "Forward cone remains straight");

        check(steering.filter(lateral(35), 1) > 0,
            "Intentional left turn");

        check(steering.filter(lateral(26), 1) > 0,
            "Steering hysteresis retained");

        check(steering.filter(lateral(20), 1) == 0,
            "Steering released inside exit threshold");

        check(steering.filter(-lateral(35), 1) < 0,
            "Intentional right turn");

        steering.reset();

        check(steering.filter(lateral(15), -1) == 0,
            "Reverse travel remains straight");

        check(steering.filter(1, 0) > 0,
            "Pure sideways steering works");

        check(steering.filter(-1, 0) < 0,
            "Immediate direction reversal works");

        check(steering.filter(0, 0) == 0,
            "Neutral releases steering");

        check(steering.filter(lateral(26), 1) == 0,
            "Neutral resets hysteresis");

        steering.filter(1, 0);
        steering.reset();

        check(steering.filter(lateral(26), 1) == 0,
            "Vehicle transition resets hysteresis");

        check(steering.filter(Float.NaN, 1) == 0,
            "Invalid input rejected");

        var custom = new BoatSteering(45, 35, true);

        check(custom.filter(lateral(40), 1) == 0,
            "Custom steering angle respected");

        var disabled = new BoatSteering(30, 22, false);

        check(disabled.filter(0.01f, 1) == 0.01f,
            "Disabled assistance preserves original input");

        System.out.println("ALL BOAT STEERING TESTS PASSED");
    }
}
