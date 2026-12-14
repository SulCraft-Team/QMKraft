package sulcraft.qmkraft.core.input;

/**
 * Output adapter for registered input bindings.
 * Widget ownership and gesture policy remain in QMKraft.
 */
public interface BindingBackend {
    boolean ready();
    boolean supports(String action);
    boolean tap(String action);
    boolean gestureTap(String action);
}
