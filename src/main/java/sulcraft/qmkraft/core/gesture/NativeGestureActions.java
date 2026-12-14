package sulcraft.qmkraft.core.gesture;

import java.util.function.Supplier;
import sulcraft.qmkraft.core.action.ActionProvider;

/** Custom HUD actions address the same lock as the native button. */
public final class NativeGestureActions implements ActionProvider {
    private final Supplier<NativeGestureRegistry> source;
    public NativeGestureActions(Supplier<NativeGestureRegistry> source) { this.source = source; }
    @Override public boolean supports(String id) { return source.get().supports(id); }
    @Override public boolean isAvailable(String id) { return supports(id); }
    @Override public boolean isActive(String id) { return source.get().locked(id); }
    @Override public void execute(String id) { source.get().toggle(id); }
}
