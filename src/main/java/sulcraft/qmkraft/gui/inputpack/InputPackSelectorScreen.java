package sulcraft.qmkraft.gui.inputpack;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import com.mojang.blaze3d.Blaze3D;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import sulcraft.qmkraft.core.profile.ProfileManager;
import sulcraft.qmkraft.core.inputpack.InputPackRepository;
import sulcraft.qmkraft.compat.minecraft.v26_3.texture.InputPackIconCache;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.nio.file.Files;

public final class InputPackSelectorScreen extends Screen {

    private final Screen parent;
    private final ProfileManager manager;

    private String pendingId;
    private String query = "";
    private String status = "";

    private List<InputPackRepository.Entry> entries =
        List.of();

    private InputPackIconCache icons;

    private InputPackList available;
    private InputPackList selected;

    private EditBox search;
    private Button done;

    public InputPackSelectorScreen(
        Screen parent,
        ProfileManager manager
    ) {
        super(Component.literal("Select Input Packs"));

        this.parent = parent;
        this.manager = manager;
        this.pendingId = manager.activeId();
    }

    @Override
    protected void init() {
        if (icons != null) icons.close();

        icons = new InputPackIconCache(
            minecraft.getTextureManager(),
            manager.repository()
        );

        int gap = 12;
        int columnWidth = Math.min(
            240, (width - 28 - gap) / 2
        );

        int totalWidth = columnWidth * 2 + gap;
        int left = (width - totalWidth) / 2;
        int right = left + columnWidth + gap;

        int listY = 62;
        int listHeight = Math.max(
            24, height - listY - 112
        );

        search = new EditBox(
            font, left, 24, totalWidth, 20,
            Component.literal("Search input packs")
        );

        search.setHint(
            Component.literal("Search input packs")
        );

        search.setValue(query);

        available = new InputPackList(
            minecraft,
            columnWidth, listHeight,
            left, listY,
            icons, false,
            entry -> {
                String before = pendingId;
                choose(entry);
                if (!Objects.equals(before, pendingId))
                    playTransferSound();
            }
        );

        selected = new InputPackList(
            minecraft,
            columnWidth, listHeight,
            right, listY,
            icons, true,
            entry -> {
                String before = pendingId;
                unchoose(entry);
                if (!Objects.equals(before, pendingId))
                    playTransferSound();
            }
        );

        addRenderableWidget(search);
        addRenderableWidget(available);
        addRenderableWidget(selected);

        search.setResponder(value -> {
            query = value;
            populate();
        });

        int y = height - 94;

        addButton("Select", left, y, columnWidth,
            () -> choose(available.selectedPack()));

        addButton("Remove", right, y, columnWidth,
            () -> unchoose(selected.selectedPack()));

        addButton("Create Input Pack",
            left, y + 22, columnWidth,
            this::createPack);

        addButton("Duplicate",
            right, y + 22, columnWidth,
            this::duplicatePack);

        addButton("Open Input Pack Folder",
            left, y + 44, columnWidth,
            this::openFolder);

        addButton("Refresh",
            right, y + 44, columnWidth,
            this::refresh);

        addButton("Cancel",
            left, y + 66, columnWidth,
            this::onClose);

        done = addButton("Done",
            right, y + 66, columnWidth,
            this::apply);

        refresh();
    }

    private Button addButton(
        String label,
        int x, int y, int w,
        Runnable action
    ) {
        return addRenderableWidget(
            Button.builder(
                Component.literal(label),
                button -> action.run()
            ).bounds(x, y, w, 20).build()
        );
    }

    private void refresh() {
        try {
            var discovered =
                manager.repository().discover();

            icons.invalidate();
            entries = discovered;

            status = entries.size()
                + " input packs found";

            populate();

        } catch (Exception e) {
            fail(e);
        }
    }

    private boolean matches(
        InputPackRepository.Entry entry
    ) {
        String needle =
            query.toLowerCase(Locale.ROOT);

        String haystack = entry.name();

        if (entry.metadata() != null) {
            haystack += " "
                + entry.metadata().description()
                + " "
                + String.join(
                    " ", entry.metadata().authors()
                );
        }

        return haystack
            .toLowerCase(Locale.ROOT)
            .contains(needle);
    }

    private boolean isPending(
        InputPackRepository.Entry entry
    ) {
        return entry.valid()
            && Objects.equals(
                pendingId, entry.id()
            );
    }

    private void populate() {
        available.populate(
            entries.stream()
                .filter(entry -> !isPending(entry))
                .filter(this::matches)
                .toList()
        );

        // Keep the selected pack visible even when
        // the search does not match it.
        selected.populate(
            entries.stream()
                .filter(this::isPending)
                .toList()
        );

        done.active = entries.stream()
            .anyMatch(this::isPending);
    }

    private void playTransferSound() {
        sulcraft.qmkraft.compat.minecraft.v26_3.audio
            .MinecraftWidgetAudio.play(
                new sulcraft.qmkraft.core.audio.WidgetSound(
                    "minecraft:ui.button.click", 1.0f, 1.0f
                )
            );
    }

    private void choose(
        InputPackRepository.Entry entry
    ) {
        if (entry == null || !entry.valid()) return;

        pendingId = entry.id();
        status = "Selected: " + entry.name();

        populate();
    }

    private void unchoose(
        InputPackRepository.Entry entry
    ) {
        if (entry == null || !isPending(entry)) return;

        pendingId = null;
        status = "Select an input pack";

        populate();
    }

    private void createPack() {
        minecraft.gui.setScreen(
            new InputPackNameScreen(
                this,
                "Create Input Pack",
                "New Input Pack",
                name -> {
                    pendingId =
                        manager.createProfile(name);
                }
            )
        );
    }

    private void duplicatePack() {
        var entry = available.selectedPack();

        if (entry == null) {
            entry = entries.stream()
                .filter(this::isPending)
                .findFirst()
                .orElse(null);
        }

        if (entry == null || !entry.valid()) {
            status = "Select a valid input pack first";
            return;
        }

        final String sourceId = entry.id();

        minecraft.gui.setScreen(
            new InputPackNameScreen(
                this,
                "Duplicate Input Pack",
                entry.name() + " (copy)",
                name -> {
                    pendingId = manager.duplicateProfile(
                        sourceId, name
                    );
                }
            )
        );
    }

    private void openFolder() {
        try {
            var directory =
                manager.inputpackDirectory();

            Files.createDirectories(directory);
            Blaze3D.openPath(directory);

        } catch (Exception e) {
            fail(e);
        }
    }

    private void apply() {
        if (pendingId == null) return;

        try {
            if (!pendingId.equals(manager.activeId())) {
                manager.select(
                    pendingId, "gameplay"
                );
            }

            onClose();

        } catch (Exception e) {
            fail(e);
        }
    }

    private void fail(Exception e) {
        status = e.getMessage() == null
            ? e.getClass().getSimpleName()
            : e.getMessage();

        Diagnostics.error(Category.INPUTPACKS, "[QMKraft] " + status);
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
            width / 2, 8, 0xFFFFFFFF
        );

        graphics.centeredText(
            font, Component.literal("Available"),
            available.getX() + available.getWidth() / 2,
            49, 0xFFFFFFFF
        );

        graphics.centeredText(
            font, Component.literal("Selected"),
            selected.getX() + selected.getWidth() / 2,
            49, 0xFFFFFFFF
        );

        graphics.centeredText(
            font,
            Component.literal(
                font.plainSubstrByWidth(
                    status, width - 16
                )
            ),
            width / 2,
            height - 108,
            0xFFBBBBBB
        );
    }

    @Override
    public void removed() {
        if (icons != null) {
            icons.close();
            icons = null;
        }

        super.removed();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
