package sulcraft.qmkraft.core.gesture;

import static sulcraft.qmkraft.core.gesture.EntityTapPolicy.Preference.*;

public final class EntityTapPolicySmokeTest {

    private static void check(boolean pass, String label) {
        if (!pass) throw new AssertionError(label);
        System.out.println("PASS: " + label);
    }

    public static void main(String[] args) {

        check(EntityTapPolicy.resolve(false, false) == USE,
            "Noncombat entities prefer interaction");

        check(EntityTapPolicy.resolve(false, true) == USE,
            "Interaction items preserved");

        check(EntityTapPolicy.resolve(true, false) == ATTACK,
            "Combat entities remain attackable");

        check(EntityTapPolicy.resolve(true, true) == USE,
            "Interaction intent overrides combat classification");

        check(EntityTapPolicy.resolve(false, false, true) == ATTACK,
            "Weapon overrides passive entity preference");

        check(EntityTapPolicy.resolve(false, true, true) == USE,
            "Recognized interaction takes priority");

        System.out.println("ALL ENTITY TAP POLICY TESTS PASSED");
    }
}
