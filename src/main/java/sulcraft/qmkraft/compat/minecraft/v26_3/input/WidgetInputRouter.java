package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import java.util.Set;
import java.util.function.BooleanSupplier;

import net.minecraft.client.Minecraft;

import sulcraft.qmkraft.core.*;
import sulcraft.qmkraft.core.input.BindingBackend;
import sulcraft.qmkraft.compat.minecraft.v26_3.layout.WidgetLayout;
import sulcraft.qmkraft.compat.minecraft.v26_3.audio.MinecraftWidgetAudio;

public final class WidgetInputRouter {

    private final BindingBackend backend;
    private final BooleanSupplier active;
    private final BooleanSupplier gestureAllowed;

    public WidgetInputRouter(
        BindingBackend backend,
        BooleanSupplier active,
        BooleanSupplier gestureAllowed
    ) {
        this.backend = backend;

        this.active = active;
        this.gestureAllowed = gestureAllowed;
    }

    public void activateBackend() {
        sulcraft.qmkraft.core.input.WidgetAvailability
            .setBackend(backend);
    }

    public boolean claim(
        FingerIdentity finger, float x, float y
    ) {
        if (!sulcraft.qmkraft.core.WidgetRuntime.hudVisibility().hudEnabled()
                || !active.getAsBoolean())
            return false;

        if (WidgetRuntime.registry().owns(finger)) return true;

        var window = Minecraft.getInstance().getWindow();
        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        float px = x * w;
        float py = y * h;

        var widgets = WidgetRuntime.registry().widgets();
        var geometry = WidgetLayout.resolve(widgets, w, h);

        // Last rendered widget gets first hit-test priority.
        for (int i = widgets.size() - 1; i >= 0; i--) {
            var widget = widgets.get(i);

            if (!sulcraft.qmkraft.core.input.WidgetAvailability
                    .interactive(widget))
                continue;


            if (!geometry.get(widget.id()).contains(px, py))
                continue;

            if (WidgetRuntime.registry().isPressed(widget.id()))
                continue;

            if (widget.suppressPrimary()) {
                if (WidgetRuntime.registry()
                        .claim(finger, widget.id())) {
                    return true;
                }
                continue;
            }

            if (widget.isPageAction()) {
                if (WidgetRuntime.registry()
                        .claim(finger, widget.id())) {
                    if (WidgetRuntime.navigate(widget.action())) {
                        MinecraftWidgetAudio.play(WidgetRuntime.soundFor(widget));
                    }
                    return true;
                }

                continue;
            }

            if (widget.isLayerAction()) {
                if (WidgetRuntime.registry()
                        .claim(finger, widget.id())) {
                    WidgetRuntime.toggleLayer(widget.action());
                    MinecraftWidgetAudio.play(WidgetRuntime.soundFor(widget));
                    WidgetRuntime.registry().acknowledge(widget.id());
                    return true;
                }

                continue;
            }

            if (widget.isProviderAction()) {
                if (WidgetRuntime.registry()
                        .claim(finger, widget.id())) {
                    if (WidgetRuntime.actions()
                            .execute(widget.action())) {
                        MinecraftWidgetAudio.play(WidgetRuntime.soundFor(widget));
                        WidgetRuntime.registry().acknowledge(widget.id());
                    }
                    return true;
                }

                continue;
            }

            if (!backend.ready()) return false;
            if (!backend.supports(widget.action())) continue;

            if (WidgetRuntime.registry().claim(finger, widget.id())) {
                MinecraftWidgetAudio.play(WidgetRuntime.soundFor(widget));
                if ("tap".equals(widget.mode())) {
                    backend.tap(widget.action());
                    WidgetRuntime.registry().acknowledge(widget.id());
                }
                return true;
            }
        }

        return false;
    }

    public boolean owns(long touchId, long fingerId) {
        return WidgetRuntime.registry().owns(
            new FingerIdentity(touchId, fingerId)
        );
    }

    public void update(Set<FingerIdentity> down) {

        var registry = WidgetRuntime.registry();
        if (!sulcraft.qmkraft.core.WidgetRuntime.hudVisibility().hudEnabled()) {
            registry.clearClaims();
            return;
        }

        registry.retainFingers(down);

        for (var event : registry.drainGestureEvents()) {
            if (registry != WidgetRuntime.registry()
                    || !registry.isCurrent(event.widget()))
                continue;

            if (!active.getAsBoolean()
                    || !gestureAllowed.getAsBoolean())
                break;

            if (dispatchGesture(event.target())) {
                MinecraftWidgetAudio.play(
                    WidgetRuntime.soundFor(event.widget())
                );
            }
        }
    }

    private boolean dispatchGesture(
        sulcraft.qmkraft.core.gesture.GestureSpec.Target target
    ) {
        return switch (target.type()) {
            case "page" -> WidgetRuntime.navigate(target.id());

            case "layer" -> {
                WidgetRuntime.toggleLayer(target.id());
                yield true;
            }

            case "provider" ->
                WidgetRuntime.actions().execute(target.id());

            case "binding" ->
                backend.gestureTap(target.id());

            default -> false;
        };
    }

}
