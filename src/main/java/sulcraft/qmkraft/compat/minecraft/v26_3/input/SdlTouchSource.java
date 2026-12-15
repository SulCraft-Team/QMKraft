package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.sdl.SDL_EventFilter;
import org.lwjgl.sdl.SDLEvents;
import org.lwjgl.sdl.SDLInit;
import sulcraft.qmkraft.core.input.TouchTracker;

public final class SdlTouchSource {

    private static final TouchTracker TRACKER =
        new TouchTracker();

    private static volatile SDL_EventFilter watch;

    private static volatile boolean touchMouseDown;

    private static volatile boolean touchActivity;

    public enum InputSource {
        TOUCH,
        KEYBOARD_MOUSE,
        CONTROLLER
    }

    private static volatile InputSource lastInputSource =
        InputSource.KEYBOARD_MOUSE;

    public static InputSource lastInputSource() {
        return lastInputSource;
    }

    public static void controllerActivity() {
        lastInputSource = InputSource.CONTROLLER;
    }

    private static void physicalActivity() {
        lastInputSource = InputSource.KEYBOARD_MOUSE;
        PHYSICAL_ACTIVITY.set(true);
    }

    private static final java.util.concurrent.atomic.AtomicBoolean
        PHYSICAL_ACTIVITY = new java.util.concurrent.atomic.AtomicBoolean();

    private static final float MOUSE_ACTIVITY_THRESHOLD = 2.0f;

    public static boolean consumePhysicalActivity() {
        return PHYSICAL_ACTIVITY.getAndSet(false);
    }

    private static void observePhysicalActivity(
        SDL_Event event, int type
    ) {
        switch (type) {
            case SDLEvents.SDL_EVENT_KEY_DOWN -> {
                if (!event.key().repeat())
                    physicalActivity();
            }

            case SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN -> {
                if (event.button().which() != -1)
                    physicalActivity();
            }

            case SDLEvents.SDL_EVENT_MOUSE_WHEEL -> {
                if (event.wheel().which() != -1)
                    physicalActivity();
            }

            case SDLEvents.SDL_EVENT_MOUSE_MOTION -> {
                var motion = event.motion();

                if (motion.which() != -1
                        && Math.hypot(
                            motion.xrel(), motion.yrel()
                        ) >= MOUSE_ACTIVITY_THRESHOLD)
                    physicalActivity();
            }

            default -> {}
        }
    }

    public static boolean ready() {
        return watch != null;
    }

    public static boolean hasTouchActivity() {
        return touchActivity;
    }


    public static boolean touchMousePressed() {
        return touchMouseDown;
    }


    private static final boolean DEBUG =
        true;

    private static boolean debugTouchLog() {
        String value = System.getProperty(
            "qmkraft.debugTouchLog",
            System.getProperty("debugtouchlog", "0")
        );

        return value.equals("1")
            || value.equalsIgnoreCase("true");
    }

    public static TouchTracker tracker() {
        return TRACKER;
    }

    public static synchronized void install() {
        if (watch != null) return;

        if ((SDLInit.SDL_WasInit(SDLInit.SDL_INIT_VIDEO)
            & SDLInit.SDL_INIT_VIDEO) == 0) return;

        var callback = SDL_EventFilter.create(
            SdlTouchSource::onEvent
        );

        if (SDLEvents.SDL_AddEventWatch(callback, 0L)) {
            watch = callback;
            sulcraft.qmkraft.core.diagnostics.Diagnostics.info(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.COMPATIBILITY, "[QMKraft] Independent SDL touch observer installed"
            );
        } else {
            callback.free();
        }
    }

    private static boolean onEvent(long userdata, long address) {
        var event = SDL_Event.create(address);
        int type = event.type();

        observePhysicalActivity(event, type);

        if ((type == SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN
                || type == SDLEvents.SDL_EVENT_MOUSE_BUTTON_UP)
                && event.button().which() == -1) {

            touchMouseDown =
                type == SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN;
        }


        if (java.nio.file.Files.exists(
                java.nio.file.Path.of(
                    "config/qmkraft/gui-input-trace"
                ))) {

            switch (type) {
                case SDLEvents.SDL_EVENT_FINGER_DOWN ->
                    sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/GuiInput] SDL FINGER_DOWN");

                case SDLEvents.SDL_EVENT_FINGER_UP ->
                    sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/GuiInput] SDL FINGER_UP");

                case SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN ->
                    sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/GuiInput] SDL MOUSE_DOWN");

                case SDLEvents.SDL_EVENT_MOUSE_BUTTON_UP ->
                    sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/GuiInput] SDL MOUSE_UP");

                default -> {}
            }
        }


        if (type == SDLEvents.SDL_EVENT_WINDOW_FOCUS_LOST) {
            touchMouseDown = false;
            PHYSICAL_ACTIVITY.set(false);
            TRACKER.clear();
            return true;
        }

        switch (type) {
            case SDLEvents.SDL_EVENT_FINGER_DOWN,
                 SDLEvents.SDL_EVENT_FINGER_MOTION,
                 SDLEvents.SDL_EVENT_FINGER_UP,
                 SDLEvents.SDL_EVENT_FINGER_CANCELED -> {

                var f = event.tfinger();

                if (type == SDLEvents.SDL_EVENT_FINGER_DOWN)
                    lastInputSource = InputSource.TOUCH;

                if (type == SDLEvents.SDL_EVENT_FINGER_DOWN
                    || type == SDLEvents.SDL_EVENT_FINGER_MOTION) {
                    touchActivity = true;

                    sulcraft.qmkraft.core.WidgetRuntime
                        .hudVisibility().activity(
                            sulcraft.qmkraft.core.input.HudVisibility
                                .Source.TOUCH
                        );
                }


                switch (type) {
                    case SDLEvents.SDL_EVENT_FINGER_DOWN ->
                        TRACKER.down(
                            f.touchID(), f.fingerID(),
                            f.x(), f.y(), f.pressure()
                        );

                    case SDLEvents.SDL_EVENT_FINGER_MOTION ->
                        TRACKER.move(
                            f.touchID(), f.fingerID(),
                            f.x(), f.y(), f.pressure()
                        );

                    case SDLEvents.SDL_EVENT_FINGER_CANCELED ->
                        TRACKER.cancel(
                            f.touchID(), f.fingerID()
                        );

                    default ->
                        TRACKER.up(
                            f.touchID(), f.fingerID(),
                            f.x(), f.y(), f.pressure()
                        );
                }

                if (debugTouchLog()) {
                    sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/SDL] type=" + type
                        + " device=" + f.touchID()
                        + " finger=" + f.fingerID()
                        + " active=" + TRACKER.snapshot().size()
                    );
                }
            }

            default -> {}
        }

        return true;
    }
}
