package sulcraft.qmkraft.core.collection;

import java.util.List;
import sulcraft.qmkraft.core.WidgetDefinition;

public interface CollectionProvider {
    List<WidgetDefinition> widgets();
    default void reset() {}

    default boolean handlesNavigation(String target) {
        return false;
    }

    default void navigate(String target) {}
}
