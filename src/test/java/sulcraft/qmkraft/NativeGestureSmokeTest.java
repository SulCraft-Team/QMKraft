package sulcraft.qmkraft;

import java.util.*;
import sulcraft.qmkraft.core.FingerIdentity;
import sulcraft.qmkraft.core.gesture.*;

public final class NativeGestureSmokeTest {
    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }
    public static void run() {
        var spec = new GestureSpec(null, null, false,
            List.of(new GestureSpec.Pattern("..", "any", "toggle_lock", null))).resolve(null);
        var registry = new NativeGestureRegistry(Map.of("sneak", spec));
        var provider = new NativeGestureActions(() -> registry);
        var finger = new FingerIdentity(1, 1);
        var down = Map.of("sneak", Set.of(finger));
        Map<String, Set<FingerIdentity>> up = Map.of();
        long ms = 1_000_000L;
        registry.update(down, 10*ms);
        check(registry.pressedOrLocked("sneak"),
            "Direct sneak active while held");
        registry.update(up, 410*ms);
        check(!registry.pressedOrLocked("sneak"),
            "Direct sneak released after hold");
        check(!registry.locked("sneak"), "Native long hold does not latch");
        registry.update(down, 1000*ms);
        registry.update(up, 1060*ms);
        check(!registry.locked("sneak"), "Native first tap does not latch");
        registry.update(down, 1140*ms);
        registry.update(up, 1200*ms);

        long quiet = spec.timing().timeoutNs(80*ms, 1);
        long confirmed = 1200*ms + quiet;

        check(!registry.locked("sneak"),
            "Double tap awaits confirmation");

        registry.update(up, confirmed - 1);

        check(!registry.locked("sneak"),
            "Lock waits for full quiet interval");

        registry.update(up, confirmed);
        check(registry.pressedOrLocked("sneak"),
            "Direct sneak remains active while locked");
        check(registry.locked("sneak") && provider.isActive("sneak"), "Native double tap locks and HUD agrees");
        registry.update(down, confirmed + 400*ms);
        registry.update(up, confirmed + 800*ms);
        check(registry.locked("sneak"), "Native long hold preserves lock");
        registry.update(down, confirmed + 1800*ms);
        registry.update(up, confirmed + 1860*ms);
        registry.update(down, confirmed + 1940*ms);
        registry.update(up, confirmed + 2000*ms);
        check(registry.locked("sneak"),
            "Unlock also awaits confirmation");

        registry.update(up, confirmed + 2000*ms + quiet);

        check(!registry.locked("sneak"),
            "Native second double tap unlocks");
        provider.execute("sneak");
        check(registry.locked("sneak"), "HUD toggles native lock");
        provider.execute("sneak");
        check(!registry.locked("sneak"), "HUD releases native lock");
        registry.update(down, 3000*ms);
        registry.update(up, 3060*ms);
        registry.update(down, 4000*ms);
        registry.update(up, 4060*ms);
        check(!registry.locked("sneak"), "Separated taps do not latch");
        registry.clear();
        registry.update(down, 5000*ms);
        registry.update(up, 5060*ms);
        registry.clear();
        registry.update(down, 5140*ms);
        registry.update(up, 5200*ms);
        check(!registry.locked("sneak"), "Clear cancels partial native sequence");
        provider.execute("sneak");
        registry.clear();
        check(!registry.locked("sneak"), "Clear releases native lock");
        // Test complete spam bursts, both unlocked and locked.
        for (boolean initiallyLocked : new boolean[] {false, true}) {
            for (int count = 3; count <= 20; count++) {
                registry.clear();

                if (initiallyLocked)
                    registry.toggle("sneak");

                long now = 10_000*ms;
                long lastRelease = now;

                for (int i = 0; i < count; i++) {
                    registry.update(down, now);

                    check(registry.pressedOrLocked("sneak"),
                        "Momentary output preserved during spam");

                    lastRelease = now + 60*ms;
                    registry.update(up, lastRelease);

                    if (registry.locked("sneak") != initiallyLocked)
                        throw new AssertionError(
                            "Lock changed during spam"
                        );

                    now += 140*ms;
                }

                long silence = spec.timing().timeoutNs(
                    (count - 1L) * 80*ms,
                    count - 1
                );

                registry.update(up, lastRelease + silence + 1);

                check(registry.locked("sneak") == initiallyLocked,
                    "Rejected " + count + "-tap burst; locked="
                        + initiallyLocked);
            }
        }

        registry.clear();

        check(!provider.supports("jump"), "Unconfigured native controls unchanged");
        boolean rejected = false;
        try {
            new NativeGestureRegistry(Map.of("sneak", new GestureSpec(null,null,true,
                List.of(new GestureSpec.Pattern("..", "any", "toggle_lock", null))).resolve(null)));
        } catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, "Unsupported native primary suppression rejected");
    }
    public static void main(String[] args) { run(); }
}
