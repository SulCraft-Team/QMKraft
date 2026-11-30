package sulcraft.sultouchbuttons.core.action;

public interface ActionProvider {
    boolean supports(String action);
    boolean isAvailable(String action);
    void execute(String action);
    boolean isActive(String action);
}
