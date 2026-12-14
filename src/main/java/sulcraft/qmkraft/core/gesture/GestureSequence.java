package sulcraft.qmkraft.core.gesture;

import java.util.List;

public final class GestureSequence {
    private final GestureSpec.Resolved config;
    private final boolean strictCompletion;
    private boolean rejected;

    private List<GestureSpec.Pattern> candidates = List.of();
    private final StringBuilder sequence = new StringBuilder();

    private GestureSpec.Pattern best;
    private boolean down;

    private long pressedAt;
    private long releasedAt;
    private long deadline;
    private long gapSum;
    private int gaps;

    public GestureSequence(GestureSpec.Resolved config) {
        this(config, false);
    }

    public GestureSequence(
        GestureSpec.Resolved config,
        boolean strictCompletion
    ) {
        this.config = config;
        this.strictCompletion = strictCompletion;
    }

    // Caller advances expired sequences before starting a press.
    public void press(long now, boolean locked) {
        if (down) return;

        if (sequence.isEmpty()) {
            candidates = config.patterns().stream()
                .filter(p -> p.matchesState(locked))
                .toList();
        } else {
            gapSum += Math.max(0L, now - releasedAt);
            gaps++;
        }

        down = true;
        pressedAt = now;
    }

    public GestureSpec.Pattern release(long now) {
        if (!down) return null;

        down = false;
        releasedAt = now;

        // A rejected burst remains rejected until silence.
        if (rejected) {
            deadline = now
                + config.timing().timeoutNs(gapSum, gaps);
            return null;
        }

        long duration = Math.max(0L, now - pressedAt);

        sequence.append(
            duration >= config.timing().tapThresholdMs() * 1_000_000L
                ? '-' : '.'
        );

        String prefix = sequence.toString();

        candidates = candidates.stream()
            .filter(p -> p.sequence().startsWith(prefix))
            .toList();

        // Invalid continuation cancels the sequence.
        if (candidates.isEmpty()) {
            if (strictCompletion) {
                best = null;
                rejected = true;
                deadline = now
                    + config.timing().timeoutNs(gapSum, gaps);
            } else {
                reset();
            }
            return null;
        }

        boolean longer = false;

        for (var pattern : candidates) {
            if (pattern.sequence().equals(prefix)) {
                best = pattern;
            } else {
                longer = true;
            }
        }

        if (best != null && !longer
                && !strictCompletion
                && config.timing().immediateIfUnambiguous()) {
            return finish();
        }

        deadline = now + config.timing().timeoutNs(gapSum, gaps);
        return null;
    }

    public GestureSpec.Pattern advance(long now) {
        // Never time out in the middle of a held press.
        if (down || sequence.isEmpty()
                || now - deadline < 0) return null;

        return finish();
    }

    private GestureSpec.Pattern finish() {
        var result = best;
        reset();
        return result;
    }

    public void reset() {
        rejected = false;
        sequence.setLength(0);
        candidates = List.of();
        best = null;
        down = false;
        gapSum = 0;
        gaps = 0;
        deadline = 0;
    }
}
