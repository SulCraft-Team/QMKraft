package sulcraft.qmkraft.core.state;

public interface StateProvider {
    FeatureState read(String id);
}
