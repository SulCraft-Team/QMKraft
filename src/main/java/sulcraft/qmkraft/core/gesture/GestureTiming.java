package sulcraft.qmkraft.core.gesture;

public record GestureTiming(
    Integer tapThresholdMs,
    Completion completion
) {
    public record Completion(
        String mode,
        Integer initialTimeoutMs,
        Double multiplier,
        Integer minimumMs,
        Integer maximumMs,
        Boolean immediateIfUnambiguous
    ) {}

    public record Resolved(
        int tapThresholdMs,
        String mode,
        int initialTimeoutMs,
        double multiplier,
        int minimumMs,
        int maximumMs,
        boolean immediateIfUnambiguous
    ) {
        public long timeoutNs(long gapSumNs, int gaps) {
            double ms = initialTimeoutMs;

            if ("adaptive".equals(mode)) {
                if (gaps > 0) {
                    ms = gapSumNs / (double) gaps
                        / 1_000_000.0 * multiplier;
                }

                ms = Math.max(minimumMs,
                    Math.min(maximumMs, ms));
            }

            return Math.round(ms * 1_000_000.0);
        }
    }

    private static <T> T pick(T local, T inherited, T fallback) {
        return local != null ? local
            : inherited != null ? inherited : fallback;
    }

    private static Completion completionOf(GestureTiming timing) {
        return timing != null && timing.completion() != null
            ? timing.completion()
            : new Completion(null, null, null, null, null, null);
    }

    private static void validateMs(int value) {
        if (value < 1 || value > 10000)
            throw new IllegalArgumentException(
                "Gesture timing must be between 1 and 10000 ms"
            );
    }

    public static Resolved resolve(
        GestureTiming defaults,
        Integer threshold,
        Completion override
    ) {
        var base = completionOf(defaults);
        var local = override == null
            ? new Completion(null, null, null, null, null, null)
            : override;

        int tap = pick(threshold,
            defaults == null ? null : defaults.tapThresholdMs(),
            200);

        String mode = pick(local.mode(), base.mode(), "adaptive");
        int initial = pick(local.initialTimeoutMs(),
            base.initialTimeoutMs(), 300);
        double multiplier = pick(local.multiplier(),
            base.multiplier(), 2.5);
        int min = pick(local.minimumMs(), base.minimumMs(), 150);
        int max = pick(local.maximumMs(), base.maximumMs(), 600);
        boolean immediate = pick(local.immediateIfUnambiguous(),
            base.immediateIfUnambiguous(), true);

        validateMs(tap);
        validateMs(initial);
        validateMs(min);
        validateMs(max);

        if (!"fixed".equals(mode) && !"adaptive".equals(mode))
            throw new IllegalArgumentException(
                "Unknown gesture completion mode: " + mode
            );

        if (!Double.isFinite(multiplier)
                || multiplier <= 0 || multiplier > 20
                || min > max)
            throw new IllegalArgumentException(
                "Invalid adaptive gesture timing"
            );

        return new Resolved(tap, mode, initial,
            multiplier, min, max, immediate);
    }
}
