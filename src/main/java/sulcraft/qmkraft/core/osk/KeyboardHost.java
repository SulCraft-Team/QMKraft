package sulcraft.qmkraft.core.osk;

public interface KeyboardHost {
    enum Action {
        BACKSPACE, DELETE, ENTER, LEFT, RIGHT,
        UP, DOWN, HOME, END, TAB,
        SELECT_ALL, COPY, CUT, PASTE,
        ESCAPE, HIDE,
        F1, F2, F3, F4, F5, F6,
        F7, F8, F9, F10, F11, F12
    }

    boolean available();
    boolean insertText(String text);
    boolean perform(Action action, boolean shift);

    default boolean perform(
            Action action, boolean shift,
            boolean ctrl, boolean alt) {
        return !ctrl && !alt && perform(action, shift);
    }

    default boolean shortcut(
            String key, boolean shift,
            boolean ctrl, boolean alt) {
        return false;
    }
}
