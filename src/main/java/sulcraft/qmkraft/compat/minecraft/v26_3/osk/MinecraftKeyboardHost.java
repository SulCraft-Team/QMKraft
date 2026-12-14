package sulcraft.qmkraft.compat.minecraft.v26_3.osk;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

import static org.lwjgl.sdl.SDLKeycode.*;
import static org.lwjgl.sdl.SDLScancode.*;

import sulcraft.qmkraft.core.osk.KeyboardHost;

public final class MinecraftKeyboardHost implements KeyboardHost {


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

            accepted |= field.charTyped(
                new CharacterEvent(codepoint)
            );
        }

        return accepted;
    }

    @Override
    public boolean perform(Action action, boolean shift) {
        Screen screen = screen();
        GuiEventListener field = focusedField(screen);

        if (field == null)
            return false;

        int modifiers = shift ? SDL_KMOD_SHIFT : 0;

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
            default -> {
                return false;
            }
        }

        KeyEvent event = new KeyEvent(
            scancode, keycode, modifiers
        );

        if (action == Action.ENTER || action == Action.TAB)
            return screen.keyPressed(event);

        return field.keyPressed(event);
    }
}
