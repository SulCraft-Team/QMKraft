package sulcraft.qmkraft.gui.inputpack;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class InputPackNameScreen extends Screen {

    @FunctionalInterface
    public interface NameAction {
        void accept(String name) throws Exception;
    }

    private final Screen parent;
    private final String initialName;
    private final NameAction action;

    private EditBox name;
    private String error = "";

    public InputPackNameScreen(
        Screen parent,
        String title,
        String initialName,
        NameAction action
    ) {
        super(Component.literal(title));

        this.parent = parent;
        this.initialName = initialName;
        this.action = action;
    }

    @Override
    protected void init() {
        int w = Math.min(240, width - 24);
        int x = (width - w) / 2;
        int y = height / 2 - 30;

        name = new EditBox(
            font, x, y, w, 20,
            Component.literal("Input pack name")
        );

        name.setMaxLength(128);
        name.setValue(initialName);

        addRenderableWidget(name);

        addRenderableWidget(
            Button.builder(
                Component.literal("Cancel"),
                button -> onClose()
            ).bounds(x, y + 48, (w - 8) / 2, 20)
            .build()
        );

        addRenderableWidget(
            Button.builder(
                Component.literal("Done"),
                button -> submit()
            ).bounds(
                x + (w + 8) / 2,
                y + 48,
                (w - 8) / 2,
                20
            ).build()
        );

        setInitialFocus(name);
    }

    private void submit() {
        String value = name.getValue().strip();

        if (value.isEmpty()) {
            error = "Enter a name";
            return;
        }

        try {
            action.accept(value);
            onClose();

        } catch (Exception e) {
            error = e.getMessage() == null
                ? "Operation failed"
                : e.getMessage();
        }
    }

    @Override
    public void extractRenderState(
        GuiGraphicsExtractor graphics,
        int mouseX, int mouseY,
        float partialTick
    ) {
        super.extractRenderState(
            graphics, mouseX, mouseY, partialTick
        );

        graphics.centeredText(
            font, title,
            width / 2, height / 2 - 48,
            0xFFFFFFFF
        );

        graphics.centeredText(
            font,
            Component.literal(
                font.plainSubstrByWidth(
                    error, width - 24
                )
            ),
            width / 2, height / 2 + 1,
            0xFFFF7777
        );
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
