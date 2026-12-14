package sulcraft.qmkraft.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import sulcraft.qmkraft.core.profile.ProfileManager;

public final class QMKraftOptionsScreen extends Screen {
    private final Screen parent;
    private final ProfileManager manager;

    public QMKraftOptionsScreen(
        Screen parent,
        ProfileManager manager
    ) {
        super(Component.literal("QMKraft Options"));
        this.parent = parent;
        this.manager = manager;
    }

    @Override
    protected void init() {
        int w = Math.min(220, width - 24);
        int x = (width - w) / 2;
        int y = Math.max(34, height / 2 - 60);

        addButton("Input Packs", x, y, w,
            () -> minecraft.gui.setScreen(
                new sulcraft.qmkraft.gui.inputpack
                    .InputPackSelectorScreen(this, manager)
            ));

        addButton("Layout Editor", x, y + 24, w,
            () -> openPlaceholder("Layout Editor"));

        addButton("Layers & Pages", x, y + 48, w,
            () -> openPlaceholder("Layers & Pages"));

        addButton("Input Settings", x, y + 72, w,
            () -> minecraft.gui.setScreen(new InputSettingsScreen(this)));

        addButton("Advanced", x, y + 96, w,
            () -> minecraft.gui.setScreen(
                new ProfileScreen(this, manager)
            ));

        addButton("Done", x, height - 28, w,
            this::onClose);
    }

    private void addButton(
        String label, int x, int y, int w,
        Runnable action
    ) {
        addRenderableWidget(
            Button.builder(
                Component.literal(label),
                button -> action.run()
            )
            .bounds(x, y, w, 20)
            .build()
        );
    }

    private void openPlaceholder(String name) {
        minecraft.gui.setScreen(
            new WorkInProgressScreen(this, name)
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
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
