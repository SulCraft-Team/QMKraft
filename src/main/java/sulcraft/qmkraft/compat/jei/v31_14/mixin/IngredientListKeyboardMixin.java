package sulcraft.qmkraft.compat.jei.v31_14.mixin;

import mezz.jei.api.gui.handlers.IGuiProperties;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import sulcraft.qmkraft.compat.jei.v31_14.JeiKeyboardViewport;

@Pseudo
@Mixin(
    targets = "mezz.jei.gui.overlay.GuiPropertiesCache$Updater",
    remap = false
)
public abstract class IngredientListKeyboardMixin {

    @ModifyVariable(
        method = "updateGuiProperties(Lmezz/jei/api/gui/handlers/IGuiProperties;)Lmezz/jei/gui/overlay/GuiPropertiesCache$Updater;",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0,
        remap = false
    )
    private IGuiProperties qmkraft$keyboardViewport(
            IGuiProperties properties) {

        return JeiKeyboardViewport.adapt(properties);
    }
}
