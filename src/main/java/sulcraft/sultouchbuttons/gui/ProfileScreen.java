package sulcraft.sultouchbuttons.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import sulcraft.sultouchbuttons.core.profile.ProfileManager;

public final class ProfileScreen extends Screen {
    private final Screen parent;
    private final ProfileManager manager;

    private String status = "";
    private int statusColor = 0xFFFFFFFF;

    public ProfileScreen(
        Screen parent,
        ProfileManager manager
    ) {
        super(Component.literal("SulTouchButtons"));

        this.parent = parent;
        this.manager = manager;
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(220, width - 24);
        int x = (width - buttonWidth) / 2;
        int y = height / 2 - 12;

        addRenderableWidget(
            Button.builder(
                Component.literal("Reload profile"),
                button -> reloadProfile()
            )
            .bounds(x, y, buttonWidth, 20)
            .build()
        );

        addRenderableWidget(
            Button.builder(
                Component.literal("View raw JSON"),
                button -> openJsonEditor()
            )
            .bounds(x, y + 24, buttonWidth, 20)
            .build()
        );

        addRenderableWidget(
            Button.builder(
                Component.literal("Done"),
                button -> onClose()
            )
            .bounds(x, height - 32, buttonWidth, 20)
            .build()
        );
    }

    private void openJsonEditor() {
        try {
            minecraft.gui.setScreen(
                new JsonEditorScreen(this, manager)
            );
        } catch (Exception e) {
            status = "Cannot open editor: " + e.getMessage();
            statusColor = 0xFFFF8080;
        }
    }

    private void reloadProfile() {
        try {
            manager.reload();

            status = "Profile reloaded successfully.";
            statusColor = 0xFF80FF80;
        } catch (Exception e) {
            status = "Reload failed: " + e.getMessage();
            statusColor = 0xFFFF8080;
        }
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
            "Active profile: " + manager.activeId(),
            width / 2,
            height / 2 - 40,
            0xFFCCCCCC
        );

        graphics.centeredText(
            font,
            "Layout: " + manager.activeLayout(),
            width / 2,
            height / 2 - 28,
            0xFFCCCCCC
        );

        if (!status.isEmpty()) {
            graphics.textWithWordWrap(
                font,
                Component.literal(status),
                12,
                height / 2 + 40,
                width - 24,
                statusColor
            );
        }
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
