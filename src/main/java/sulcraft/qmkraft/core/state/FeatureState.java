package sulcraft.qmkraft.core.state;

public enum FeatureState {
    ACTIVE,
    INACTIVE,
    UNAVAILABLE;

    public static FeatureState of(boolean active) {
        return active ? ACTIVE : INACTIVE;
    }
}
