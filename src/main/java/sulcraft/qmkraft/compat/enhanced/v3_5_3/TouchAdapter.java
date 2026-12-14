package sulcraft.qmkraft.compat.enhanced.v3_5_3;

import dev.isxander.controlify.touch.TouchInput;
import dev.isxander.controlify.touch.TouchPad;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import sulcraft.qmkraft.core.*;
import sulcraft.qmkraft.compat.minecraft.v26_3.layout.WidgetLayout;
import sulcraft.qmkraft.compat.minecraft.v26_3.audio.MinecraftWidgetAudio;
import sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin.TouchPadAccessor;

import java.util.HashSet;
import java.util.List;

public final class TouchAdapter {

    static {
        sulcraft.qmkraft.compat.minecraft.v26_3.input
            .HudModeTransitions.setCompatibilityCleanup(
                CustomKeyCleanup::releaseAll
            );

        sulcraft.qmkraft.compat.minecraft.v26_3.layout
            .HotbarGeometry.setTouchVisibility(TouchPad::active);

        sulcraft.qmkraft.compat.minecraft.v26_3.layout
            .NativeHudRuntime.setActivation(TouchPad::active);

    }

    private static FingerIdentity identity(TouchInput.Finger f) {
        return new FingerIdentity(f.touchId(), f.fingerId());
    }

    private static final
        sulcraft.qmkraft.compat.minecraft.v26_3.input.WidgetInputRouter ROUTER =
            new sulcraft.qmkraft.compat.minecraft.v26_3.input.WidgetInputRouter(
                new EnhancedBindingBackend(),
                TouchPad::active,
                () -> Minecraft.getInstance().player != null
                    && dev.isxander.controlify.utils.MinecraftUtil
                        .getScreen() == null
            );

    static {
        if (!sulcraft.qmkraft.compat.minecraft.v26_3.input
                .NativeWidgetRouting.enabled()) {
            ROUTER.activateBackend();
        }
    }

    public static boolean claim(TouchInput.Finger f) {
        var quarantined =
            sulcraft.qmkraft.core.input.TouchRuntime
                .tracker().snapshot().stream()
                .anyMatch(contact ->
                    contact.deviceId() == f.touchId()
                    && contact.fingerId() == f.fingerId()
                    && sulcraft.qmkraft.compat.minecraft.v26_3.input
                        .NativeWorldGestureRuntime.blockedByScreen(contact)
                );

        if (quarantined)
            return true;

        if (sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWidgetRouting.enabled())
            return WidgetRuntime.registry().owns(identity(f));

        return ROUTER.claim(identity(f), f.x(), f.y());
    }

    public static boolean owns(long touchId, long fingerId) {
        return ROUTER.owns(touchId, fingerId);
    }

    public static void update(List<TouchInput.Finger> fingers) {
        if (sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWidgetRouting.enabled())
            return;

        var down = new HashSet<FingerIdentity>();

        for (var finger : fingers) {
            down.add(identity(finger));
        }

        ROUTER.update(down);
    }

    public static void clear() {
        CustomKeyCleanup.releaseAll();

        if (!sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeWidgetRouting.enabled())
            WidgetRuntime.registry().clearClaims();
    }



}
