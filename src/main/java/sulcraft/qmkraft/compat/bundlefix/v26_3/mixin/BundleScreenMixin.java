package sulcraft.qmkraft.compat.bundlefix.v26_3.mixin;

import net.minecraft.client.Minecraft;
import sulcraft.qmkraft.core.settings.InputSettings;
import sulcraft.qmkraft.core.settings.InputSettings.Option;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import sulcraft.qmkraft.compat.bundlefix.v26_3.BundlePanelLayout;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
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

    @Unique
    private boolean qmkraft$bundleEnabled() {
        if (InputSettings.current().get(Option.BUNDLE_FIX))
            return true;

        qmkraft$closeBundlePanel();
        return false;
    }

    @Unique private Slot qmkraft$bundle;
    @Unique private Slot qmkraft$quietHover;

    @Unique private int qmkraft$x;
    @Unique private int qmkraft$y;
    @Unique private int qmkraft$page;
    @Unique private BundlePanelLayout qmkraft$layout;
    @Unique private BundleContents qmkraft$renderedContents;
    @Unique private boolean qmkraft$consumeRelease;

    @Unique private Slot qmkraft$heldBundle;
    @Unique private net.minecraft.world.item.ItemStack qmkraft$heldStack;
    @Unique private long qmkraft$holdStarted;
    @Unique private boolean qmkraft$movingBundle;
    @Unique private Slot qmkraft$moveSource;

    @Unique private Slot qmkraft$nestTarget;
    @Unique private ItemStack qmkraft$nestCarried;
    @Unique private ItemStack qmkraft$nestDestination;
    @Unique private long qmkraft$nestStarted;
    @Unique private boolean qmkraft$nestCancelled;

    @Unique
    private void qmkraft$clearNest() {
        qmkraft$nestTarget = null;
        qmkraft$nestCarried = null;
        qmkraft$nestDestination = null;
        qmkraft$nestStarted = 0;
        qmkraft$nestCancelled = false;
    }

    @Unique
    private boolean qmkraft$beginNest(Slot target) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.gui.screen() instanceof CreativeModeInventoryScreen)
            return false;

        if (target == null || !target.isActive())
            return false;

        ItemStack carried = menu.getCarried();
        ItemStack destination = target.getItem();

        if (carried.get(DataComponents.BUNDLE_CONTENTS) == null
                || destination.get(DataComponents.BUNDLE_CONTENTS) == null)
            return false;

        qmkraft$clearNest();
        qmkraft$nestTarget = target;
        qmkraft$nestCarried = carried.copy();
        qmkraft$nestDestination = destination.copy();
        qmkraft$nestStarted = System.nanoTime();
        qmkraft$consumeRelease = true;

        return true;
    }

    @Unique
    private void qmkraft$finishNest(MouseButtonEvent event) {
        Slot target = qmkraft$nestTarget;

        if (target == null)
            return;

        ItemStack carried = qmkraft$nestCarried;
        ItemStack destination = qmkraft$nestDestination;

        boolean held = System.nanoTime() - qmkraft$nestStarted
            >= 350_000_000L;

        boolean cancelled = qmkraft$nestCancelled
            || getHoveredSlot(event.x(), event.y()) != target;

        qmkraft$clearNest();

        Minecraft mc = Minecraft.getInstance();

        if (cancelled || mc.player == null || mc.gameMode == null
                || !target.isActive()
                || !ItemStack.matches(menu.getCarried(), carried)
                || !ItemStack.matches(target.getItem(), destination))
            return;

        // Short tap: preserve vanilla vacuum behavior.
        if (!held) {
            slotClicked(target, target.index, 0,
                ContainerInput.PICKUP);
            return;
        }

        // Long hold: insert carried bundle into destination.
        if (carried.getCount() != 1 || destination.getCount() != 1
                || !target.allowModification(mc.player)
                || !target.mayPickup(mc.player)
                || !target.mayPlace(carried)
                || !target.mayPlace(destination)
                || target.getMaxStackSize(carried) < 1
                || target.getMaxStackSize(destination) < 1)
            return;

        // Identical stacks cannot reliably use the swap path.
        if (ItemStack.isSameItemSameComponents(carried, destination))
            return;

        BundleContents contents =
            destination.get(DataComponents.BUNDLE_CONTENTS);

        if (contents == null)
            return;

        // Validate using copies, never the actual inventory.
        var preview = contents.asMutable();

        if (preview.tryInsert(carried.copy()) != 1)
            return;

        ItemStack expected = destination.copy();
        expected.set(DataComponents.BUNDLE_CONTENTS,
            preview.toImmutable());

        // Transaction 1: swap the two bundles.
        slotClicked(target, target.index, 1,
            ContainerInput.PICKUP);

        if (!ItemStack.matches(menu.getCarried(), destination)
                || !ItemStack.matches(target.getItem(), carried))
            return;

        // Transaction 2: vacuum the original carried bundle
        // into the original destination bundle.
        slotClicked(target, target.index, 0,
            ContainerInput.PICKUP);

        if (target.hasItem()
                || !ItemStack.matches(menu.getCarried(), expected))
            return;

        // Transaction 3: return the destination to its slot.
        slotClicked(target, target.index, 0,
            ContainerInput.PICKUP);

        qmkraft$quietHover = target;
    }

    @Unique
    private void qmkraft$clearHold() {
        qmkraft$heldBundle = null;
        qmkraft$heldStack = null;
        qmkraft$holdStarted = 0;
    }

    @Unique
    private void qmkraft$beginHold(Slot slot) {
        qmkraft$heldBundle = slot;
        qmkraft$heldStack = slot.getItem().copy();
        qmkraft$holdStarted = System.nanoTime();
        qmkraft$consumeRelease = true;
    }

    @Unique
    private boolean qmkraft$tryPickup() {
        Slot source = qmkraft$heldBundle;

        if (source == null)
            return false;

        if (System.nanoTime() - qmkraft$holdStarted
                < 350_000_000L)
            return false;

        Minecraft mc = Minecraft.getInstance();

        if (!menu.getCarried().isEmpty()
                || mc.player == null
                || mc.gameMode == null
                || !source.isActive()
                || !source.mayPickup(mc.player)
                || !net.minecraft.world.item.ItemStack.matches(
                    source.getItem(), qmkraft$heldStack)) {
            qmkraft$clearHold();
            return false;
        }

        qmkraft$closeBundlePanel();
        qmkraft$quietHover = source;

        slotClicked(source, source.index, 0,
            ContainerInput.PICKUP);

        qmkraft$movingBundle = !menu.getCarried().isEmpty();
        qmkraft$moveSource = qmkraft$movingBundle ? source : null;
        qmkraft$consumeRelease = true;

        return qmkraft$movingBundle;
    }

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
        if (!qmkraft$bundleEnabled())
            return;

        if (qmkraft$heldBundle != null
                && sulcraft.qmkraft.compat.minecraft.v26_3.input
                    .SdlTouchSource.touchMousePressed()) {
            qmkraft$tryPickup();
        }

        BundleContents contents = qmkraft$contents();

        if (contents == null || contents.isEmpty()
                || !menu.getCarried().isEmpty()) {
            qmkraft$bundle = null;

            Slot hover = getHoveredSlot(mouseX, mouseY);

            qmkraft$quietHover = null;

            // BundleFix owns bundle tooltips while enabled.
            // Ordinary item tooltips remain vanilla.
            if (hover != null
                    && hover.getItem().get(
                        DataComponents.BUNDLE_CONTENTS) != null) {
                ci.cancel();
                return;
            }

            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;

        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        qmkraft$layout = BundlePanelLayout.create(
            contents.size(), screenW, screenH, qmkraft$page
        );

        var layout = qmkraft$layout;
        qmkraft$page = layout.page();
        qmkraft$renderedContents = contents;

        int w = layout.width();
        int h = layout.height();

        qmkraft$x = Math.max(4, Math.min(
            leftPos + qmkraft$bundle.x + 20,
            screenW - w - 4
        ));

        qmkraft$y = Math.max(4, Math.min(
            topPos + qmkraft$bundle.y - h,
            screenH - h - 4
        ));

        int x = qmkraft$x;
        int y = qmkraft$y;

        graphics.nextStratum();

        graphics.fill(x - 3, y - 3, x + w + 3, y + h + 3,
            0xFF705080);
        graphics.fill(x - 2, y - 2, x + w + 2, y + h + 2,
            0xFF201828);

        for (int i = 0; i < layout.visibleCount(); i++) {
            int index = layout.firstIndex() + i;
            int sx = x + (i % layout.columns()) * 24;
            int sy = y + (i / layout.columns()) * 24;

            boolean hovered = mouseX >= sx && mouseX < sx + 24
                && mouseY >= sy && mouseY < sy + 24;

            graphics.fill(sx + 1, sy + 1, sx + 23, sy + 23,
                hovered ? 0xFF79638A : 0xFF40334D);

            var stack = contents.items().get(index).create();

            graphics.item(stack, sx + 4, sy + 4, index);
            graphics.itemDecorations(font, stack, sx + 4, sy + 4);
        }

        int footer = y + layout.gridHeight();

        if (layout.pages() > 1) {
            graphics.fill(x, footer, x + 24, footer + 24,
                layout.page() > 0 ? 0xFF665078 : 0xFF302638);

            graphics.fill(x + w - 24, footer, x + w, footer + 24,
                layout.page() + 1 < layout.pages()
                    ? 0xFF665078 : 0xFF302638);

            graphics.centeredText(font, "<", x + 12,
                footer + 8, 0xFFFFFFFF);

            graphics.centeredText(font, ">", x + w - 12,
                footer + 8, 0xFFFFFFFF);

            graphics.centeredText(font,
                (layout.page() + 1) + "/" + layout.pages(),
                x + w / 2, footer + 8, 0xFFFFFFFF);

            footer += 24;
        }

        float fullness = contents.weight().result()
            .map(value -> value.floatValue())
            .orElse(0f);

        fullness = Math.max(0f, Math.min(1f, fullness));

        graphics.fill(x, footer + 3, x + w, footer + 16,
            0xFF40334D);

        graphics.fill(x + 1, footer + 4,
            x + 1 + (int)((w - 2) * fullness), footer + 15,
            fullness >= 1f ? 0xFFCA9840 : 0xFF7861CC);

        graphics.centeredText(font,
            Math.round(fullness * 100) + "%",
            x + w / 2, footer + 5, 0xFFFFFFFF);

        ci.cancel();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void qmkraft$clickBundle(
        MouseButtonEvent event, boolean doubleClick,
        CallbackInfoReturnable<Boolean> cir
    ) {

        if (!qmkraft$bundleEnabled())
            return;

        if (event.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT)
            return;

        if (!menu.getCarried().isEmpty()) {
            qmkraft$bundle = null;

            Slot target = getHoveredSlot(event.x(), event.y());

            qmkraft$quietHover = target != null
                && (target.getItem()
                    .get(DataComponents.BUNDLE_CONTENTS) != null
                    || menu.getCarried()
                        .get(DataComponents.BUNDLE_CONTENTS) != null)
                ? target : null;

            if (qmkraft$beginNest(target)) {
                cir.setReturnValue(true);
                return;
            }

            // Continue through vanilla's item insertion.
            return;
        }

        qmkraft$quietHover = null;

        if (qmkraft$handleOpenPanel(event)) {
            cir.setReturnValue(true);
            return;
        }

        Slot slot = getHoveredSlot(event.x(), event.y());


        if (slot == null)
            return;

        BundleContents candidate = slot.getItem()
            .get(DataComponents.BUNDLE_CONTENTS);

        if (candidate == null || candidate.isEmpty())
            return;


        qmkraft$beginHold(slot);

        qmkraft$bundle = slot;
        qmkraft$page = 0;
        qmkraft$layout = null;
        qmkraft$renderedContents = null;
        qmkraft$consumeRelease = true;
        cir.setReturnValue(true);
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void qmkraft$releaseBundle(
        MouseButtonEvent event,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (qmkraft$consumePanelRelease(event))
            cir.setReturnValue(true);
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void qmkraft$dragBundle(
        MouseButtonEvent event, double dx, double dy,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (qmkraft$nestTarget != null
                && getHoveredSlot(event.x(), event.y())
                    != qmkraft$nestTarget) {
            qmkraft$nestCancelled = true;
        }

        if (qmkraft$consumeRelease && event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT)
            cir.setReturnValue(true);
    }

    @Override
    public boolean qmkraft$handleOpenPanel(MouseButtonEvent event) {
        if (!qmkraft$bundleEnabled())
            return false;

        if (event.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT
                || !menu.getCarried().isEmpty())
            return false;

        Minecraft mc = Minecraft.getInstance();
        BundleContents contents = qmkraft$contents();

        if (contents != null && !contents.isEmpty()) {
            Slot hovered = getHoveredSlot(event.x(), event.y());

            if (hovered == qmkraft$bundle) {
                Slot source = qmkraft$bundle;

                qmkraft$closeBundlePanel();
                qmkraft$quietHover = source;
                qmkraft$beginHold(source);

                return true;
            }

            var layout = qmkraft$layout;

            // Never select from stale or not-yet-rendered geometry.
            if (layout == null
                    || !contents.equals(qmkraft$renderedContents)) {
                qmkraft$consumeRelease = true;
                return true;
            }

            double x = event.x() - qmkraft$x;
            double y = event.y() - qmkraft$y;

            if (x >= -3 && x < layout.width() + 3
                    && y >= -3 && y < layout.height() + 3) {

                if (layout.pages() > 1
                        && y >= layout.gridHeight()
                        && y < layout.gridHeight() + 24) {

                    if (x >= 0 && x < 24)
                        qmkraft$page = Math.max(0, layout.page() - 1);

                    else if (x >= layout.width() - 24
                            && x < layout.width())
                        qmkraft$page = Math.min(
                            layout.pages() - 1, layout.page() + 1
                        );

                    qmkraft$layout = null;
                    qmkraft$consumeRelease = true;
                    return true;
                }

                int index = layout.indexAt(x, y);

                if (index >= 0 && index < contents.size()
                        && mc.getConnection() != null
                        && mc.player != null && mc.gameMode != null
                        && qmkraft$bundle.allowModification(mc.player)) {

                    Slot source = qmkraft$bundle;

                    if (contents.getSelectedItemIndex() != index) {
                        BundleItem.toggleSelectedItem(
                            source.getItem(), index
                        );

                        mc.getConnection().send(
                            new ServerboundSelectBundleItemPacket(
                                source.index, index
                            )
                        );
                    }

                    qmkraft$quietHover = source;
                    qmkraft$bundle = null;
                    qmkraft$layout = null;
                    qmkraft$renderedContents = null;

                    slotClicked(
                        source, source.index, 1,
                        ContainerInput.PICKUP
                    );
                }

                qmkraft$consumeRelease = true;
                return true;
            }

            qmkraft$quietHover = qmkraft$bundle;
            qmkraft$bundle = null;
            qmkraft$consumeRelease = true;
            return true;
        }


        return false;
    }

    @Override
    public boolean qmkraft$consumePanelRelease(MouseButtonEvent event) {
        if (qmkraft$consumeRelease && event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) {
            if (qmkraft$nestTarget != null) {
                if (InputSettings.current().get(Option.BUNDLE_FIX))
                    qmkraft$finishNest(event);

                qmkraft$clearNest();
                qmkraft$consumeRelease = false;
                return true;
            }

            if (InputSettings.current().get(Option.BUNDLE_FIX)) {
                qmkraft$tryPickup();

                if (qmkraft$movingBundle) {
                    Minecraft mc = Minecraft.getInstance();

                    Slot target = getHoveredSlot(
                        event.x(), event.y()
                    );

                    var carried = menu.getCarried();

                    if (target != null
                            && target != qmkraft$moveSource
                            && target.isActive()
                            && !target.hasItem()
                            && !carried.isEmpty()
                            && carried.get(
                                DataComponents.BUNDLE_CONTENTS) != null
                            && target.mayPlace(carried)
                            && mc.player != null
                            && mc.gameMode != null) {

                        qmkraft$quietHover = target;

                        slotClicked(
                            target, target.index, 0,
                            ContainerInput.PICKUP
                        );
                    }
                }
            }

            qmkraft$clearHold();
            qmkraft$movingBundle = false;
            qmkraft$moveSource = null;
            qmkraft$consumeRelease = false;
            return true;
        }

        return false;
    }

    @Override
    public void qmkraft$closeBundlePanel() {
        qmkraft$clearNest();
        qmkraft$clearHold();
        qmkraft$movingBundle = false;
        qmkraft$moveSource = null;
        qmkraft$bundle = null;
        qmkraft$quietHover = null;
        qmkraft$page = 0;
        qmkraft$layout = null;
        qmkraft$renderedContents = null;
    }

}
