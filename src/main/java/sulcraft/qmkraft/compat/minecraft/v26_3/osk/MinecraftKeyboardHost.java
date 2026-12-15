package sulcraft.qmkraft.compat.minecraft.v26_3.osk;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

import static org.lwjgl.sdl.SDLKeycode.*;
import static org.lwjgl.sdl.SDLScancode.*;

import sulcraft.qmkraft.core.osk.KeyboardHost;

public final class MinecraftKeyboardHost implements KeyboardHost {


    private static java.util.function.Predicate<GuiEventListener>
        externalFieldDetector = field -> false;

    public static void registerExternalFieldDetector(
            java.util.function.Predicate<GuiEventListener> detector) {
        externalFieldDetector =
            detector != null ? detector : field -> false;
    }

    public static boolean externallyManaged(GuiEventListener field) {
        return field != null && externalFieldDetector.test(field);
    }

    private static Screen observedScreen;
    private static GuiEventListener observedField;

    public static void observe(
            Screen screen, GuiEventListener field) {
        if (screen != null && usable(field)) {
            observedScreen = screen;
            observedField = field;
        }
    }

    public static void clearObservation() {
        observedScreen = null;
        observedField = null;
    }

    private static boolean usable(GuiEventListener field) {
        if (field instanceof EditBox box)
            return box.canConsumeInput();

        if (field instanceof MultiLineEditBox box)
            return box.isFocused()
                && box.active && box.visible;

        return false;
    }

    public static GuiEventListener focusedField(Screen screen) {
        GuiEventListener nativeField = hierarchyField(screen);

        if (nativeField != null)
            return nativeField;

        return screen != null
            && observedScreen == screen
            && usable(observedField)
            ? observedField : null;
    }

    private static GuiEventListener hierarchyField(Screen screen) {
        if (screen == null)
            return null;

        GuiEventListener current = screen;

        for (int depth = 0; depth < 32; depth++) {
            if (current instanceof EditBox box) {
                return box.canConsumeInput() ? box : null;
            }

            if (current instanceof MultiLineEditBox box) {
                return box.isFocused()
                    && box.active && box.visible
                    ? box : null;
            }

            if (!(current instanceof ContainerEventHandler container))
                return null;

            GuiEventListener next = container.getFocused();

            if (next == null || next == current)
                return null;

            current = next;
        }

        return null;
    }

    private Screen screen() {
        return Minecraft.getInstance().gui.screen();
    }

    @Override
    public boolean available() {
        return focusedField(screen()) != null;
    }

    @Override
    public boolean insertText(String text) {
        Screen screen = screen();
        GuiEventListener field = focusedField(screen);

        if (field == null || text == null)
            return false;

        boolean accepted = false;

        for (int codepoint : text.codePoints().toArray()) {
            if (screen() != screen
                    || focusedField(screen) != field)
                break;

            var event = new CharacterEvent(codepoint);

            if (screen instanceof CreativeModeInventoryScreen
                    && !externallyManaged(field)) {
                // Let vanilla refresh creative search results.
                accepted |= screen.charTyped(event);
            } else {
                accepted |= field.charTyped(event);
            }
        }

        return accepted;
    }

    @Override
    public boolean perform(Action action, boolean shift) {
        return perform(action, shift, false, false);
    }

    @Override
    public boolean perform(
            Action action, boolean shift,
            boolean ctrl, boolean alt) {
        Screen screen = screen();
        GuiEventListener field = focusedField(screen);

        if (field == null)
            return false;

        int modifiers = shift ? SDL_KMOD_SHIFT : 0;

        if (ctrl)
            modifiers |= SDL_KMOD_CTRL;

        if (alt)
            modifiers |= SDL_KMOD_ALT;

        int scancode;
        int keycode;

        switch (action) {
            case BACKSPACE -> {
                scancode = SDL_SCANCODE_BACKSPACE;
                keycode = SDLK_BACKSPACE;
            }
            case DELETE -> {
                scancode = SDL_SCANCODE_DELETE;
                keycode = SDLK_DELETE;
            }
            case ENTER -> {
                scancode = SDL_SCANCODE_RETURN;
                keycode = SDLK_RETURN;
            }
            case LEFT -> {
                scancode = SDL_SCANCODE_LEFT;
                keycode = SDLK_LEFT;
            }
            case RIGHT -> {
                scancode = SDL_SCANCODE_RIGHT;
                keycode = SDLK_RIGHT;
            }
            case UP -> {
                scancode = SDL_SCANCODE_UP;
                keycode = SDLK_UP;
            }
            case DOWN -> {
                scancode = SDL_SCANCODE_DOWN;
                keycode = SDLK_DOWN;
            }
            case HOME -> {
                scancode = SDL_SCANCODE_HOME;
                keycode = SDLK_HOME;
            }
            case END -> {
                scancode = SDL_SCANCODE_END;
                keycode = SDLK_END;
            }
            case TAB -> {
                scancode = SDL_SCANCODE_TAB;
                keycode = SDLK_TAB;
            }
            case SELECT_ALL -> {
                scancode = SDL_SCANCODE_A;
                keycode = SDLK_A;
                modifiers = SDL_KMOD_CTRL;
            }
            case COPY -> {
                scancode = SDL_SCANCODE_C;
                keycode = SDLK_C;
                modifiers = SDL_KMOD_CTRL;
            }
            case CUT -> {
                scancode = SDL_SCANCODE_X;
                keycode = SDLK_X;
                modifiers = SDL_KMOD_CTRL;
            }
            case PASTE -> {
                scancode = SDL_SCANCODE_V;
                keycode = SDLK_V;
                modifiers = SDL_KMOD_CTRL;
            }
            case ESCAPE -> {
                scancode = SDL_SCANCODE_ESCAPE;
                keycode = SDLK_ESCAPE;
            }
            case F1 -> {
                scancode = SDL_SCANCODE_F1;
                keycode = SDLK_F1;
            }
            case F2 -> {
                scancode = SDL_SCANCODE_F2;
                keycode = SDLK_F2;
            }
            case F3 -> {
                scancode = SDL_SCANCODE_F3;
                keycode = SDLK_F3;
            }
            case F4 -> {
                scancode = SDL_SCANCODE_F4;
                keycode = SDLK_F4;
            }
            case F5 -> {
                scancode = SDL_SCANCODE_F5;
                keycode = SDLK_F5;
            }
            case F6 -> {
                scancode = SDL_SCANCODE_F6;
                keycode = SDLK_F6;
            }
            case F7 -> {
                scancode = SDL_SCANCODE_F7;
                keycode = SDLK_F7;
            }
            case F8 -> {
                scancode = SDL_SCANCODE_F8;
                keycode = SDLK_F8;
            }
            case F9 -> {
                scancode = SDL_SCANCODE_F9;
                keycode = SDLK_F9;
            }
            case F10 -> {
                scancode = SDL_SCANCODE_F10;
                keycode = SDLK_F10;
            }
            case F11 -> {
                scancode = SDL_SCANCODE_F11;
                keycode = SDLK_F11;
            }
            case F12 -> {
                scancode = SDL_SCANCODE_F12;
                keycode = SDLK_F12;
            }
            default -> {
                return false;
            }
        }

        KeyEvent event = new KeyEvent(
            scancode, keycode, modifiers
        );

        if (screen instanceof
                net.minecraft.client.gui.screens.ChatScreen chat
                && (action == Action.UP || action == Action.DOWN)) {

            var suggestions =
                ((sulcraft.qmkraft.compat.minecraft.v26_3.mixin
                    .ChatScreenSuggestionsAccessor) chat)
                    .qmkraft$commandSuggestions();

            // Preserve vanilla autocomplete priority.
            if (suggestions != null
                    && suggestions.keyPressed(event))
                return true;

            chat.moveInHistory(
                action == Action.UP ? -1 : 1
            );

            return true;
        }

        if (externallyManaged(field)
                && action != Action.ESCAPE
                && !action.name().matches("F[0-9]+"))
            return field.keyPressed(event);

        if (action == Action.ENTER
                || action == Action.TAB
                || action == Action.UP
                || action == Action.DOWN
                || action == Action.ESCAPE
                || action.name().matches("F[0-9]+"))
            return screen.keyPressed(event);

        if (screen instanceof CreativeModeInventoryScreen)
            return screen.keyPressed(event);

        return field.keyPressed(event);
    }

    @Override
    public boolean shortcut(
            String key, boolean shift,
            boolean ctrl, boolean alt) {

        var screen = screen();

        if (screen == null || !available())
            return false;

        int scancode;
        int keycode;

        switch (key.toLowerCase(java.util.Locale.ROOT)) {
            case "a" -> {
                scancode = SDL_SCANCODE_A;
                keycode = SDLK_A;
            }
            case "b" -> {
                scancode = SDL_SCANCODE_B;
                keycode = SDLK_B;
            }
            case "c" -> {
                scancode = SDL_SCANCODE_C;
                keycode = SDLK_C;
            }
            case "d" -> {
                scancode = SDL_SCANCODE_D;
                keycode = SDLK_D;
            }
            case "e" -> {
                scancode = SDL_SCANCODE_E;
                keycode = SDLK_E;
            }
            case "f" -> {
                scancode = SDL_SCANCODE_F;
                keycode = SDLK_F;
            }
            case "g" -> {
                scancode = SDL_SCANCODE_G;
                keycode = SDLK_G;
            }
            case "h" -> {
                scancode = SDL_SCANCODE_H;
                keycode = SDLK_H;
            }
            case "i" -> {
                scancode = SDL_SCANCODE_I;
                keycode = SDLK_I;
            }
            case "j" -> {
                scancode = SDL_SCANCODE_J;
                keycode = SDLK_J;
            }
            case "k" -> {
                scancode = SDL_SCANCODE_K;
                keycode = SDLK_K;
            }
            case "l" -> {
                scancode = SDL_SCANCODE_L;
                keycode = SDLK_L;
            }
            case "m" -> {
                scancode = SDL_SCANCODE_M;
                keycode = SDLK_M;
            }
            case "n" -> {
                scancode = SDL_SCANCODE_N;
                keycode = SDLK_N;
            }
            case "o" -> {
                scancode = SDL_SCANCODE_O;
                keycode = SDLK_O;
            }
            case "p" -> {
                scancode = SDL_SCANCODE_P;
                keycode = SDLK_P;
            }
            case "q" -> {
                scancode = SDL_SCANCODE_Q;
                keycode = SDLK_Q;
            }
            case "r" -> {
                scancode = SDL_SCANCODE_R;
                keycode = SDLK_R;
            }
            case "s" -> {
                scancode = SDL_SCANCODE_S;
                keycode = SDLK_S;
            }
            case "t" -> {
                scancode = SDL_SCANCODE_T;
                keycode = SDLK_T;
            }
            case "u" -> {
                scancode = SDL_SCANCODE_U;
                keycode = SDLK_U;
            }
            case "v" -> {
                scancode = SDL_SCANCODE_V;
                keycode = SDLK_V;
            }
            case "w" -> {
                scancode = SDL_SCANCODE_W;
                keycode = SDLK_W;
            }
            case "x" -> {
                scancode = SDL_SCANCODE_X;
                keycode = SDLK_X;
            }
            case "y" -> {
                scancode = SDL_SCANCODE_Y;
                keycode = SDLK_Y;
            }
            case "z" -> {
                scancode = SDL_SCANCODE_Z;
                keycode = SDLK_Z;
            }
            default -> {
                return false;
            }
        }

        int modifiers = shift ? SDL_KMOD_SHIFT : 0;

        if (ctrl)
            modifiers |= SDL_KMOD_CTRL;

        if (alt)
            modifiers |= SDL_KMOD_ALT;

        var event = new KeyEvent(scancode, keycode, modifiers);
        var field = focusedField(screen);

        if (externallyManaged(field))
            return field.keyPressed(event);

        return screen.keyPressed(event);
    }
}
