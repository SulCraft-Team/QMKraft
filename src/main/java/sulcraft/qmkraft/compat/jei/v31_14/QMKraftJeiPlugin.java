package sulcraft.qmkraft.compat.jei.v31_14;

import java.util.Collection;
import java.util.List;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.gui.handlers.IGlobalGuiHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IJeiRuntime;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.Identifier;

import sulcraft.qmkraft.compat.minecraft.v26_3.layout.CloseScreenProvider;
import sulcraft.qmkraft.compat.minecraft.v26_3.layout.ContainerCloseButton;
import sulcraft.qmkraft.core.layout.AdaptivePlacement.Rect;

public final class QMKraftJeiPlugin implements IModPlugin {

    private IJeiRuntime runtime;

    @Override
    public Identifier getPluginUid() {
        return Identifier.parse("qmkraft:adaptive_close");
    }

    @Override
    public void registerGuiHandlers(
            IGuiHandlerRegistration registration) {

        registration.addGlobalGuiHandler(
            new IGlobalGuiHandler() {

                @Override
                public Collection<Rect2i> getGuiExtraAreas() {
                    var screen =
                        Minecraft.getInstance().gui.screen();

                    var b = ContainerCloseButton.exclusion(screen);

                    var areas =
                        new java.util.ArrayList<Rect2i>();

                    if (b != null) {
                        areas.add(new Rect2i(
                            b.x() - 2,
                            b.y() - 2,
                            b.width() + 4,
                            b.height() + 4
                        ));
                    }

                    int top = sulcraft.qmkraft.compat.minecraft.v26_3
                        .osk.KeyboardOverlay.visibleKeyboardTop(screen);

                    if (screen != null
                            && top >= 0
                            && top < screen.height) {
                        areas.add(new Rect2i(
                            0,
                            top,
                            screen.width,
                            screen.height - top
                        ));
                    }

                    return areas;
                }
            }
        );
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime next) {
        runtime = next;

        sulcraft.qmkraft.compat.minecraft.v26_3.osk
            .MinecraftKeyboardHost.registerExternalFieldDetector(
                field -> field instanceof
                    mezz.jei.gui.input.GuiTextFieldFilter
            );

        ContainerCloseButton.registerProvider(
            new CloseScreenProvider() {

                @Override
                public Rect geometry(Screen screen) {
                    var current = runtime;

                    if (current == null
                            || screen != current.getRecipesGui())
                        return null;

                    return current.getScreenHelper()
                        .getGuiProperties(screen)
                        .map(p -> new Rect(
                            p.guiLeft(),
                            p.guiTop(),
                            p.guiXSize(),
                            p.guiYSize()
                        ))
                        .orElse(null);
                }

                @Override
                public void close(Screen screen) {
                    var current = runtime;

                    if (current != null
                            && screen == current.getRecipesGui()) {
                        screen.onClose();
                    }
                }
            }
        );
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;

        sulcraft.qmkraft.compat.minecraft.v26_3.osk
            .MinecraftKeyboardHost.registerExternalFieldDetector(null);
        ContainerCloseButton.registerProvider(null);
    }
}
