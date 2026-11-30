package sulcraft.qmkraft.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class WorkInProgressScreen extends Screen {
    private final Screen parent;

    public WorkInProgressScreen(Screen parent, String name) {
        super(Component.literal(name));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int w = Math.min(200, width - 24);

        addRenderableWidget(
            Button.builder(
                Component.literal("Done"),
                button -> onClose()
            )
            .bounds((width - w) / 2, height - 32, w, 20)
            .build()
        );
    }

    @Override
    public void extractRenderState(
        GuiGraphicsExtractor graphics,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        super.extractRenderState(
            graphics, mouseX, mouseY, partialTick
        );

        graphics.centeredText(
            font, title, width / 2, 18, 0xFFFFFFFF
        );

        graphics.centeredText(
            font,
            "Not implemented yet - WIP",
            width / 2,
            height / 2,
            0xFFAAAAAA
        );
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
