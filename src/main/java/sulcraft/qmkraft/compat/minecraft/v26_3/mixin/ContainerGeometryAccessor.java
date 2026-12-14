package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerGeometryAccessor {

    @Accessor("leftPos")
    int qmkraft$left();

    @Accessor("topPos")
    int qmkraft$top();

    @Accessor("imageWidth")
    int qmkraft$width();

    @Accessor("imageHeight")
    int qmkraft$height();
}
