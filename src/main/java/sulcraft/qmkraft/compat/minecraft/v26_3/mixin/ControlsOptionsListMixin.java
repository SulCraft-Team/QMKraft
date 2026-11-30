package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import sulcraft.qmkraft.QMKraft;
import sulcraft.qmkraft.gui.QMKraftOptionsScreen;

@Mixin(OptionsList.class)
public abstract class ControlsOptionsListMixin {

    @ModifyVariable(
        method = "addSmall(Lnet/minecraft/client/gui/components/AbstractWidget;Lnet/minecraft/client/gui/components/AbstractWidget;)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 1
    )
    private AbstractWidget qmkraft$fillControllerRow(
        AbstractWidget right,
        AbstractWidget left,
        AbstractWidget originalRight
    ) {
        if (right != null || left == null) {
            return right;
        }

        if (!(left.getMessage().getContents()
                instanceof TranslatableContents contents)
            || !contents.getKey().equals("controlify.gui.button")) {
            return right;
        }

        var minecraft = Minecraft.getInstance();

        if (!(minecraft.gui.screen()
                instanceof ControlsScreen parent)) {
            return right;
        }

        return Button.builder(
            Component.literal("QMKraft Options"),
            button -> minecraft.gui.setScreen(
                new QMKraftOptionsScreen(
                    parent, QMKraft.profiles()
                )
            )
        ).build();
    }
}
