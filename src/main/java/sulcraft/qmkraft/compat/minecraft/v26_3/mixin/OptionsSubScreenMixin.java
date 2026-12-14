package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import sulcraft.qmkraft.QMKraft;
import sulcraft.qmkraft.gui.QMKraftOptionsScreen;

@Mixin(OptionsSubScreen.class)
public abstract class OptionsSubScreenMixin {

    @Shadow
    protected OptionsList list;

    @Inject(method = "addContents", at = @At("TAIL"))
    private void qmkraft$ensureSettingsEntry(CallbackInfo ci) {
        if (!((Object) this instanceof ControlsScreen parent))
            return;

        if (list == null)
            return;

        // Preserve an existing paired QMKraft button.
        for (ContainerEventHandler entry : list.children()) {
            for (var child : entry.children()) {
                if (child instanceof AbstractWidget widget
                        && widget.getMessage().getString()
                            .equals("QMKraft Options")) {
                    return;
                }
            }
        }

        // Request a native full-width row.
        // Minecraft owns positioning, scrolling and resizing.
        list.addBig(
            Button.builder(
                Component.literal("QMKraft Options"),
                button -> Minecraft.getInstance().gui.setScreen(
                    new QMKraftOptionsScreen(
                        parent, QMKraft.profiles()
                    )
                )
            ).build()
        );
    }
}
