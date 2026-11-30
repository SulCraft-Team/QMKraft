package sulcraft.qmkraft.gui.inputpack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.RenderPipelines;

import sulcraft.qmkraft.core.inputpack.InputPackRepository;
import sulcraft.qmkraft.compat.minecraft.v26_3.texture.InputPackIconCache;

import java.util.List;
import java.util.function.Consumer;

public final class InputPackList
    extends ObjectSelectionList<InputPackList.Row> {

    private final InputPackIconCache icons;
    private final Consumer<InputPackRepository.Entry> transfer;
    private final boolean selectedColumn;

    public InputPackList(
        Minecraft minecraft,
        int width,
        int height,
        int x,
        int y,
        InputPackIconCache icons,
        boolean selectedColumn,
        Consumer<InputPackRepository.Entry> transfer
    ) {
        super(minecraft, width, height, y, 42);

        setX(x);

        this.icons = icons;
        this.selectedColumn = selectedColumn;
        this.transfer = transfer;
    }

    @Override
    public int getRowWidth() {
        return Math.max(32, getWidth() - 12);
    }

    public void populate(
        List<InputPackRepository.Entry> entries
    ) {
        setSelected(null);

        replaceEntries(
            entries.stream().map(Row::new).toList()
        );
    }

    public InputPackRepository.Entry selectedPack() {
        Row row = getSelected();
        return row == null ? null : row.pack;
    }

    @Override
    public boolean mouseClicked(
        MouseButtonEvent event,
        boolean doubleClick
    ) {
        System.out.println(
            "[QMKraft] List click: "
                + event.x() + ", " + event.y()
                + " button=" + event.button()
                + " selectedColumn=" + selectedColumn
        );

        if ((event.button() == 0 || event.button() == 1)
            && isMouseOver(event.x(), event.y())) {

            Row row = getEntryAtPosition(
                event.x(), event.y()
            );

            if (row != null) {
                setSelected(row);

                boolean overIcon =
                    event.x() >= row.getContentX()
                    && event.x() < row.getContentX() + 32
                    && event.y() >= row.getContentY()
                    && event.y() < row.getContentY() + 32;

                System.out.println(
                    "[QMKraft] Pack=" + row.pack.name()
                        + " icon=" + overIcon
                        + " valid=" + row.pack.valid()
                );

                if (row.pack.valid()
                    && (overIcon || (event.button() == 0 && doubleClick))) {

                    transfer.accept(row.pack);
                    return true;
                }
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    public final class Row
        extends ObjectSelectionList.Entry<Row> {

        private final InputPackRepository.Entry pack;

        private Row(InputPackRepository.Entry pack) {
            this.pack = pack;
        }

        @Override
        public Component getNarration() {
            return Component.literal(
                pack.name() +
                (pack.valid() ? "" : ", unavailable")
            );
        }

        @Override
        public void extractContent(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            boolean hovered,
            float partialTick
        ) {
            int x = getContentX();
            int y = getContentY();

            graphics.blit(
                icons.get(pack),
                x, y,
                x + 32, y + 32,
                0f, 1f, 0f, 1f
            );

            int textX = x + 37;
            int textWidth = Math.max(
                1, getContentWidth() - 37
            );

            var font = minecraft.font;

            graphics.text(
                font,
                font.plainSubstrByWidth(
                    pack.name(), textWidth
                ),
                textX, y + 1,
                pack.valid()
                    ? 0xFFFFFFFF
                    : 0xFFFF7777
            );

            String description;

            if (!pack.valid()) {
                description = pack.error() == null
                    ? "Unsupported inputpack"
                    : pack.error();
            } else {
                description = pack.metadata().description();

                if (description == null
                    || description.isBlank()) {
                    description = pack.source()
                        .kind().name();
                }
            }

            graphics.text(
                font,
                font.plainSubstrByWidth(
                    description, textWidth
                ),
                textX, y + 13,
                0xFFAAAAAA
            );

            if (pack.metadata() != null
                && !pack.metadata().version().isBlank()) {
                graphics.text(
                    font,
                    font.plainSubstrByWidth(
                        "v" + pack.metadata().version(),
                        textWidth
                    ),
                    textX, y + 24,
                    0xFF888888
                );
            }

            if (hovered && pack.valid()) {
                graphics.fill(
                    x, y, x + 32, y + 32,
                    0x99000000
                );

                boolean overIcon =
                    mouseX >= x && mouseX < x + 32
                    && mouseY >= y && mouseY < y + 32;

                String sprite = selectedColumn
                    ? "unselect" : "select";

                if (overIcon) sprite += "_highlighted";

                graphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    Identifier.withDefaultNamespace(
                        "transferable_list/" + sprite
                    ),
                    x, y, 32, 32
                );
            }
        }

        @Override
        public boolean mouseClicked(
            MouseButtonEvent event,
            boolean doubleClick
        ) {
            if (event.button() == 0 && pack.valid()) {
                boolean iconClicked =
                    event.x() >= getContentX()
                    && event.x() < getContentX() + 32
                    && event.y() >= getContentY()
                    && event.y() < getContentY() + 32;

                if (iconClicked || doubleClick) {
                    transfer.accept(pack);
                    return true;
                }
            }

            return super.mouseClicked(
                event, doubleClick
            );
        }
    }
}
