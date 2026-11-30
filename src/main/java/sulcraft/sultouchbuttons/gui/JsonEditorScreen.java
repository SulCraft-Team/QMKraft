package sulcraft.sultouchbuttons.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import sulcraft.sultouchbuttons.core.profile.ProfileManager;

public final class JsonEditorScreen extends Screen {
    private final Screen parent;
    private final ProfileManager manager;

    private String original;
    private String draft;
    private String status = "";
    private int statusColor = 0xFFFFFFFF;

    private boolean confirmDiscard;
    private MultiLineEditBox editor;

    public JsonEditorScreen(
        Screen parent,
        ProfileManager manager
    ) throws java.io.IOException {
        super(Component.literal("Edit profile JSON"));

        this.parent = parent;
        this.manager = manager;
        this.original = manager.readActiveJson();
        this.draft = original;
    }

    @Override
    protected void init() {
        editor = MultiLineEditBox.builder()
            .setX(12)
            .setY(42)
            .setShowBackground(true)
            .setShowDecorations(true)
            .build(
                font,
                width - 24,
                Math.max(20, height - 122),
                Component.literal("Profile JSON")
            );

        editor.setCharacterLimit(2 * 1024 * 1024);
        editor.setValue(draft);

        editor.setValueListener(value -> {
            draft = value;
            confirmDiscard = false;
            status = "";
        });

        addRenderableWidget(editor);

        int gap = 4;
        int buttonWidth = (width - 24 - gap * 3) / 4;
        int y = height - 32;

        addButton("Validate", 12, y, buttonWidth,
            this::validateDraft);

        addButton("Format", 12 + buttonWidth + gap,
            y, buttonWidth, this::formatDraft);

        addButton("Save & apply",
            12 + (buttonWidth + gap) * 2,
            y, buttonWidth, this::saveDraft);

        addButton("Cancel",
            12 + (buttonWidth + gap) * 3,
            y, buttonWidth, this::onClose);
    }

    private void addButton(
        String label,
        int x,
        int y,
        int w,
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

    private void report(String message, boolean success) {
        status = message;
        statusColor = success ? 0xFF80FF80 : 0xFFFF8080;
    }

    private void validateDraft() {
        try {
            manager.validateJson(draft);
            report("Profile is valid.", true);
        } catch (Exception e) {
            report(e.getMessage(), false);
        }
    }

    private void formatDraft() {
        try {
            editor.setValue(manager.formatJson(draft));
            draft = editor.getValue();
            report("Profile formatted.", true);
        } catch (Exception e) {
            report(e.getMessage(), false);
        }
    }

    private void saveDraft() {
        try {
            if (!original.equals(manager.readActiveJson())) {
                report(
                    "File changed externally. Reopen editor before saving.",
                    false
                );
                return;
            }

            manager.saveAndApplyJson(draft);

            original = manager.readActiveJson();
            editor.setValue(original);
            draft = original;

            report("Profile saved and applied.", true);
        } catch (Exception e) {
            report(e.getMessage(), false);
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
            font, title, width / 2, 10, 0xFFFFFFFF
        );

        graphics.centeredText(
            font,
            manager.activeId() + ".json"
                + (draft.equals(original) ? "" : " *"),
            width / 2,
            26,
            0xFFCCCCCC
        );

        if (status != null && !status.isEmpty()) {
            graphics.textWithWordWrap(
                font,
                Component.literal(status),
                12,
                height - 72,
                width - 24,
                statusColor
            );
        }
    }

    @Override
    public void onClose() {
        if (!draft.equals(original) && !confirmDiscard) {
            confirmDiscard = true;
            report(
                "Unsaved changes. Press Cancel again to discard.",
                false
            );
            return;
        }

        minecraft.gui.setScreen(parent);
    }
}
