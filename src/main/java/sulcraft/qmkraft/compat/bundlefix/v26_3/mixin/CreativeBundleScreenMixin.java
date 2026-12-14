package sulcraft.qmkraft.compat.bundlefix.v26_3.mixin;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.CreativeModeTab;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import sulcraft.qmkraft.compat.bundlefix.v26_3.BundlePanelAccess;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeBundleScreenMixin {

    @Inject(
        method = "mouseClicked",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$panelFirst(
        MouseButtonEvent event,
        boolean doubleClick,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (((BundlePanelAccess) (Object) this)
                .qmkraft$handleOpenPanel(event)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
        method = "mouseReleased",
        at = @At("HEAD"),
        cancellable = true
    )
    private void qmkraft$panelRelease(
        MouseButtonEvent event,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (((BundlePanelAccess) (Object) this)
                .qmkraft$consumePanelRelease(event)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "selectTab", at = @At("HEAD"))
    private void qmkraft$tabChanged(
        CreativeModeTab tab,
        CallbackInfo ci
    ) {
        ((BundlePanelAccess) (Object) this)
            .qmkraft$closeBundlePanel();
    }
}
