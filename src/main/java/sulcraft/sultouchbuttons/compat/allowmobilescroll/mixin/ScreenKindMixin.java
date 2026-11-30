package sulcraft.sultouchbuttons.compat.allowmobilescroll.mixin;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
    targets = "ru.evga314.dragscroll.touch.ScreenKind",
    remap = false
)
public abstract class ScreenKindMixin {

    @Shadow @Final @Mutable
    public boolean customScroll;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sul$recognizeChestTracker(
        Class<?> screenClass,
        CallbackInfo ci
    ) {
        if (screenClass.getName().equals(
            "red.jackf.chesttracker.impl.gui.screen.ChestTrackerScreen"
        )) {
            this.customScroll = true;
        }
    }
}
