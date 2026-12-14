package sulcraft.qmkraft.core.gesture;

import java.util.List;

public record GestureSpec(
    Integer tapThresholdMs,
    GestureTiming.Completion completion,
    Boolean suppressPrimary,
    List<Pattern> patterns
) {
    public record Target(String type, String id) {
        public Target {
            if (type == null || id == null
                    || id.isBlank() || id.length() > 256)
                throw new IllegalArgumentException(
                    "Invalid gesture action target"
                );

            switch (type) {
                case "binding", "provider" -> {
                    if (!id.matches("[a-z0-9_.-]+:[a-z0-9/._-]+"))
                        throw new IllegalArgumentException(
                            "Invalid gesture action identifier"
                        );
                }
                case "page", "layer" -> {}
                default -> throw new IllegalArgumentException(
                    "Unknown gesture action type: " + type
                );
            }
        }
    }

    public record Pattern(
        String sequence,
        String when,
        String effect,
        Target action
    ) {
        public Pattern {
            when = when == null ? "any" : when;

            if (sequence == null
                    || !sequence.matches("[.-]{1,64}"))
                throw new IllegalArgumentException(
                    "Invalid gesture sequence"
                );

            if (!List.of("any", "locked", "unlocked").contains(when))
                throw new IllegalArgumentException(
                    "Invalid gesture condition"
                );

            if (effect == null || !List.of(
                    "lock", "unlock", "toggle_lock", "trigger"
                ).contains(effect))
                throw new IllegalArgumentException(
                    "Invalid gesture effect"
                );

            if ("trigger".equals(effect) != (action != null))
                throw new IllegalArgumentException(
                    "Trigger effects require an action target"
                );
        }

        public boolean matchesState(boolean locked) {
            return "any".equals(when)
                || (locked && "locked".equals(when))
                || (!locked && "unlocked".equals(when));
        }
    }

    public record Resolved(
        GestureTiming.Resolved timing,
        boolean suppressPrimary,
        List<Pattern> patterns
    ) {}

    public GestureSpec {
        patterns = patterns == null
            ? List.of() : List.copyOf(patterns);

        if (patterns.isEmpty() || patterns.size() > 64)
            throw new IllegalArgumentException(
                "Expected between 1 and 64 gesture patterns"
            );

        for (int i = 0; i < patterns.size(); i++) {
            for (int j = i + 1; j < patterns.size(); j++) {
                var a = patterns.get(i);
                var b = patterns.get(j);

                if (a.sequence().equals(b.sequence())
                        && (a.when().equals(b.when())
                            || "any".equals(a.when())
                            || "any".equals(b.when())))
                    throw new IllegalArgumentException(
                        "Ambiguous duplicate gesture: "
                        + a.sequence()
                    );
            }
        }
    }

    public Resolved resolve(GestureTiming defaults) {
        return new Resolved(
            GestureTiming.resolve(defaults,
                tapThresholdMs, completion),
            Boolean.TRUE.equals(suppressPrimary),
            patterns
        );
    }
}
