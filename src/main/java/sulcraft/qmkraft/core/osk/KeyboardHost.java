package sulcraft.qmkraft.core.osk;

public interface KeyboardHost {
    enum Action {
        BACKSPACE, DELETE, ENTER, LEFT, RIGHT,
        UP, DOWN, HOME, END, TAB,
        SELECT_ALL, COPY, CUT, PASTE
    }

    boolean available();
    boolean insertText(String text);
    boolean perform(Action action, boolean shift);
}
