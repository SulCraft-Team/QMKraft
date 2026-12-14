package sulcraft.qmkraft.compat.enhanced.v3_5_3;

import dev.isxander.controlify.touch.TouchInput;
import dev.isxander.controlify.touch.TouchPad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import sulcraft.qmkraft.core.*;
import sulcraft.qmkraft.compat.minecraft.v26_3.layout.WidgetLayout;
import sulcraft.qmkraft.compat.minecraft.v26_3.audio.MinecraftWidgetAudio;
import sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin.TouchPadAccessor;

import java.util.HashSet;
import java.util.List;

public final class TouchAdapter {

    static {
        sulcraft.qmkraft.compat.minecraft.v26_3.layout
            .HotbarGeometry.setTouchVisibility(TouchPad::active);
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

    public static boolean claim(TouchInput.Finger f) {
        return ROUTER.claim(identity(f), f.x(), f.y());
    }

    public static boolean owns(long touchId, long fingerId) {
        return ROUTER.owns(touchId, fingerId);
    }

    public static void update(List<TouchInput.Finger> fingers) {
        var down = new HashSet<FingerIdentity>();

        for (var finger : fingers) {
            down.add(identity(finger));
        }

        ROUTER.update(down);
    }

    public static void clear() {
        CustomKeyCleanup.releaseAll();
        WidgetRuntime.registry().clearClaims();
    }

    public static void render(GuiGraphicsExtractor graphics) {
        if (!TouchPad.active()) return;

        sulcraft.qmkraft.compat.minecraft.v26_3.layout
            .WidgetRenderer.render(graphics);
    }

}
