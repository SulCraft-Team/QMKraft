package sulcraft.qmkraft.compat.bundlefix.v26_3.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientBundleTooltip;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.component.BundleContents;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class BundleScreenMixin implements sulcraft.qmkraft.compat.bundlefix.v26_3.BundlePanelAccess {
    @Shadow protected AbstractContainerMenu menu;
    @Shadow protected int leftPos;
    @Shadow protected int topPos;

    @Shadow
    private Slot getHoveredSlot(double x, double y) {
        throw new AssertionError();
    }

    @Shadow
    protected abstract void slotClicked(
        Slot slot, int index, int button, ContainerInput input
    );

    @Unique private Slot qmkraft$bundle;
    @Unique private Slot qmkraft$quietHover;

    @Unique private int qmkraft$x;
    @Unique private int qmkraft$y;
    @Unique private int qmkraft$height;
    @Unique private boolean qmkraft$consumeRelease;

    @Unique
    private BundleContents qmkraft$contents() {
        if (qmkraft$bundle == null || !qmkraft$bundle.isActive())
            return null;

        return qmkraft$bundle.getItem()
            .get(DataComponents.BUNDLE_CONTENTS);
    }

    @Inject(method = "extractTooltip", at = @At("HEAD"), cancellable = true)
    private void qmkraft$renderBundle(
        GuiGraphicsExtractor graphics, int mouseX, int mouseY,
        CallbackInfo ci
    ) {
        BundleContents contents = qmkraft$contents();

        if (contents == null || contents.isEmpty()
                || !menu.getCarried().isEmpty()) {
            qmkraft$bundle = null;

            if (qmkraft$quietHover != null) {
                Slot hovered = getHoveredSlot(mouseX, mouseY);

                if (hovered == qmkraft$quietHover
                        && hovered.getItem()
                            .get(DataComponents.BUNDLE_CONTENTS) != null) {
                    ci.cancel();
                    return;
                }

                qmkraft$quietHover = null;
            }

            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;

        ClientBundleTooltip tooltip = new ClientBundleTooltip(contents);

        int w = tooltip.getWidth(font);
        int h = tooltip.getHeight(font);

        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        qmkraft$x = Math.max(4, Math.min(
            leftPos + qmkraft$bundle.x + 20,
            screenW - w - 4
        ));

        qmkraft$y = Math.max(4, Math.min(
            topPos + qmkraft$bundle.y - h,
            screenH - h - 4
        ));

        qmkraft$height = h;

        graphics.nextStratum();
        graphics.fill(
            qmkraft$x - 3, qmkraft$y - 3,
            qmkraft$x + w + 3, qmkraft$y + h + 3,
            0xF0201828
        );

        tooltip.extractImage(
            font, qmkraft$x, qmkraft$y, w, h, graphics
        );

        ci.cancel();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void qmkraft$clickBundle(
        MouseButtonEvent event, boolean doubleClick,
        CallbackInfoReturnable<Boolean> cir
    ) {
        System.out.println(
            "[QMKraft/Bundle] Click x=" + event.x()
            + " y=" + event.y()
            + " button=" + event.button()
            + " carried=" + menu.getCarried()
            + " panel=" + (qmkraft$bundle != null)
        );

        if (event.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT)
            return;

        if (!menu.getCarried().isEmpty()) {
            qmkraft$bundle = null;

            Slot target = getHoveredSlot(event.x(), event.y());

            qmkraft$quietHover = target != null
                && target.getItem()
                    .get(DataComponents.BUNDLE_CONTENTS) != null
                ? target : null;

            // Continue through vanilla's item insertion.
            return;
        }

        qmkraft$quietHover = null;

        if (qmkraft$handleOpenPanel(event)) {
            cir.setReturnValue(true);
            return;
        }

        Slot slot = getHoveredSlot(event.x(), event.y());

        System.out.println(
            "[QMKraft/Bundle] Hovered slot="
            + (slot == null ? "none" : slot.index)
            + " item="
            + (slot == null ? "none" : slot.getItem())
        );

        if (slot == null)
            return;

        BundleContents candidate = slot.getItem()
            .get(DataComponents.BUNDLE_CONTENTS);

        if (candidate == null || candidate.isEmpty())
            return;

        System.out.println(
            "[QMKraft/Bundle] Opening contents: "
            + candidate.size() + " entries"
        );

        qmkraft$bundle = slot;
        qmkraft$consumeRelease = true;
        cir.setReturnValue(true);
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void qmkraft$releaseBundle(
        MouseButtonEvent event,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (qmkraft$consumeRelease && event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) {
            qmkraft$consumeRelease = false;
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void qmkraft$dragBundle(
        MouseButtonEvent event, double dx, double dy,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (qmkraft$consumeRelease && event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT)
            cir.setReturnValue(true);
    }

    @Override
    public boolean qmkraft$handleOpenPanel(MouseButtonEvent event) {
        if (event.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT
                || !menu.getCarried().isEmpty())
            return false;

        Minecraft mc = Minecraft.getInstance();
        BundleContents contents = qmkraft$contents();

        if (contents != null && !contents.isEmpty()) {
            double x = event.x() - qmkraft$x;
            double y = event.y() - qmkraft$y;

            if (x >= -3 && x < 99
                    && y >= -3 && y < qmkraft$height + 3) {

                int rows = (Math.min(12, contents.size()) + 3) / 4;
                int shown = contents.getNumberOfItemsToShow();

                if (x >= 0 && x < 96 && y >= 0 && y < rows * 24) {
                    int col = (int) x / 24;
                    int row = (int) y / 24;

                    int order = (rows - 1 - row) * 4 + (3 - col);

                    if (contents.size() > 12)
                        order--;

                    int index = shown - 1 - order;

                    if (order >= 0 && index >= 0 && index < shown
                            && mc.getConnection() != null
                            && mc.player != null && mc.gameMode != null
                            && qmkraft$bundle.allowModification(mc.player)) {

                        System.out.println(
                            "[QMKraft/Bundle] Extracting index=" + index
                        );

                        Slot source = qmkraft$bundle;

                        BundleItem.toggleSelectedItem(
                            source.getItem(), index
                        );

                        mc.getConnection().send(
                            new ServerboundSelectBundleItemPacket(
                                source.index, index
                            )
                        );

                        qmkraft$quietHover = source;
                        qmkraft$bundle = null;

                        slotClicked(
                            source, source.index, 1,
                            ContainerInput.PICKUP
                        );
                    }
                }

                qmkraft$consumeRelease = true;
                return true;
            }

            qmkraft$bundle = null;
            qmkraft$consumeRelease = true;
            return true;
        }


        return false;
    }

    @Override
    public boolean qmkraft$consumePanelRelease(MouseButtonEvent event) {
        if (qmkraft$consumeRelease && event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) {
            qmkraft$consumeRelease = false;
            return true;
        }

        return false;
    }

    @Override
    public void qmkraft$closeBundlePanel() {
        qmkraft$bundle = null;
        qmkraft$quietHover = null;
    }

}
