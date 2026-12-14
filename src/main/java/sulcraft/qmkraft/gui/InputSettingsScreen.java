package sulcraft.qmkraft.gui;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import sulcraft.qmkraft.core.settings.InputSettings;
import sulcraft.qmkraft.core.settings.InputSettings.Option;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class InputSettingsScreen extends Screen {
    private final Screen parent;
    private final int requestedPage;
    private final InputSettings settings = InputSettings.current();
    private final List<Description> descriptions = new ArrayList<>();
    private int page, pages;
    private String error = "";
    private record Description(String text, int y) {}

    public InputSettingsScreen(Screen parent) { this(parent, 0); }

    private InputSettingsScreen(Screen parent, int page) {
        super(Component.literal("QMKraft Input Settings"));
        this.parent = parent;
        this.requestedPage = page;
    }

    @Override
    protected void init() {
        descriptions.clear();
        int w = Math.min(320, width - 24);
        int x = (width - w) / 2;
        var options = Option.values();
        // Reserve room for descriptions and navigation at large GUI scales.
        int rowHeight = 68;
        int perPage = Math.max(1, (height - 80) / rowHeight);
        pages = (options.length + perPage - 1) / perPage;
        page = Math.min(requestedPage, pages - 1);
        for (int i = page * perPage; i < Math.min(options.length, (page + 1) * perPage); i++) {
            var option = options[i];
            int y = 30 + (i - page * perPage) * rowHeight;
            String lock = settings.lockedBy(option);
            var button = addRenderableWidget(Button.builder(label(option), b -> {
                try {
                    settings.set(option, !settings.get(option));
                    b.setMessage(label(option));
                    error = "";
                } catch (IOException | RuntimeException e) {
                    error = "Could not save setting. See log.";
                    Diagnostics.error(Category.SETTINGS, "[QMKraft] " + e.getMessage());
                }
            }).bounds(x, y, w, 20).build());
            button.active = lock == null && !settings.readOnly();
            int nextY = describe(option.description, y + 23, w);
            if (lock != null) describe("Locked: -D" + lock + "=" + settings.get(option), nextY, w);
        }
        int navWidth = (w - 8) / 3;
        int navY = height - 28;
        var prev = addRenderableWidget(Button.builder(Component.literal("Previous"), b -> open(page - 1))
            .bounds(x, navY, navWidth, 20).build());
        prev.active = page > 0;
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(x + navWidth + 4, navY, navWidth, 20).build());
        var next = addRenderableWidget(Button.builder(Component.literal("Next"), b -> open(page + 1))
            .bounds(x + 2 * (navWidth + 4), navY, navWidth, 20).build());
        next.active = page + 1 < pages;
    }

    private int describe(String text, int y, int w) {
        // Wrap even long JVM property names at small GUI widths.
        while (!text.isEmpty()) {
            String line = font.plainSubstrByWidth(text, w);
            if (line.isEmpty()) break;
            if (line.length() < text.length()) {
                int space = line.lastIndexOf(' ');
                if (space > 0) line = line.substring(0, space);
            }
            descriptions.add(new Description(line, y));
            y += 10;
            text = text.substring(line.length()).stripLeading();
        }
        return y;
    }

    private Component label(Option option) {
        return Component.literal(option.label + ": " + (settings.get(option) ? "ON" : "OFF")
            + (settings.lockedBy(option) == null ? "" : " (Locked)"));
    }

    private void open(int page) {
        minecraft.gui.setScreen(new InputSettingsScreen(parent, page));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, 8, 0xFFFFFFFF);
        graphics.centeredText(font, (page + 1) + " / " + pages, width / 2, 19, 0xFFAAAAAA);
        for (var description : descriptions) {
            graphics.centeredText(font, description.text(), width / 2, description.y(), 0xFFCCCCCC);
        }
        String message = settings.readOnly() ? "Invalid settings file; original preserved." : error;
        if (!message.isEmpty()) graphics.centeredText(font, message, width / 2, height - 42, 0xFFFF7777);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }
}
