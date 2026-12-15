package sulcraft.qmkraft.compat.jei.v31_14;

import mezz.jei.api.gui.handlers.IGuiProperties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import sulcraft.qmkraft.compat.minecraft.v26_3.osk.KeyboardOverlay;

public record JeiKeyboardViewport(
        IGuiProperties original,
        int screenHeight
) implements IGuiProperties {

    private static int lastReportedTop = Integer.MIN_VALUE;

    public static int availableHeight(int height, int keyboardTop) {
        if (keyboardTop <= 0 || keyboardTop >= height)
            return height;

        return keyboardTop;
    }

    public static IGuiProperties adapt(IGuiProperties original) {
        if (original == null)
            return null;

        while (original instanceof JeiKeyboardViewport adapted)
            original = adapted.original();

        var screen = Minecraft.getInstance().gui.screen();

        int top = KeyboardOverlay.visibleKeyboardTop(screen);

        int height = availableHeight(
            original.screenHeight(), top
        );

        if (lastReportedTop != top) {
            lastReportedTop = top;

            sulcraft.qmkraft.core.diagnostics.Diagnostics.info(
                sulcraft.qmkraft.core.diagnostics.DiagnosticProvider
                    .Category.COMPATIBILITY,
                "[JEI/OSK] Screen height: "
                    + original.screenHeight()
                    + ", available height: " + height
                    + ", keyboard top: " + top
            );
        }

        if (height == original.screenHeight())
            return original;

        return new JeiKeyboardViewport(original, height);
    }

    @Override
    public Class<? extends Screen> screenClass() {
        return original.screenClass();
    }

    @Override
    public int guiLeft() {
        return original.guiLeft();
    }

    @Override
    public int guiTop() {
        return original.guiTop();
    }

    @Override
    public int guiXSize() {
        return original.guiXSize();
    }

    @Override
    public int guiYSize() {
        return original.guiYSize();
    }

    @Override
    public int screenWidth() {
        return original.screenWidth();
    }
}
