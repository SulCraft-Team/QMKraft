package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import com.mojang.blaze3d.platform.SDLEventHandler;

import sulcraft.qmkraft.compat.enhanced.EnhancedPresence;

import net.minecraft.client.Minecraft;

import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.sdl.SDLEvents;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SDLEventHandler.class, priority = 1100)
public abstract class NativeSyntheticMouseMixin {

    private static boolean qmkraft$inTouchWorld() {
        var mc = Minecraft.getInstance();

        return mc != null
            && mc.player != null
            && mc.gui.screen() == null
            && !EnhancedPresence.supported();
    }

    @Inject(
        method = "handleMouseButtonEvent",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$preventWorldClick(
        SDL_Event event,
        CallbackInfo ci
    ) {
        if (event.button().which() == -1
                && event.type() == SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN
                && qmkraft$inTouchWorld()) {

            // World touches belong to QMKraft, not SDL's mouse.
            ci.cancel();
        }

        // Mouse releases remain available for vanilla cleanup.
    }

    @Inject(
        method = "handleMouseMotionEvent",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$preventDuplicateCamera(
        SDL_Event event,
        CallbackInfo ci
    ) {
        if (event.motion().which() == -1
                && qmkraft$inTouchWorld()) {
            ci.cancel();
        }
    }
}
