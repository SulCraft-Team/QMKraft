package sulcraft.qmkraft.compat.inventoryhud.v3_4_37.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import sulcraft.qmkraft.compat.minecraft.v26_3.layout.HotbarGeometry;

@Pseudo
@Mixin(
    targets = "dlovin.inventoryhud.gui.renderers.HotBarArmorRenderer",
    remap = false
)
public abstract class ArmorCounterMixin {

    @org.spongepowered.asm.mixin.Unique
    private static boolean qmkraft$reported;


    @ModifyArgs(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Ldlovin/inventoryhud/gui/renderers/HotBarArmorRenderer;pushAndRender(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIZLnet/minecraft/resources/Identifier;Lnet/minecraft/world/item/ItemStack;Ljava/lang/String;ZFI)V",
            remap = false
        ),
        remap = false,
        require = 0
    )
    private void qmkraft$moveCounters(Args args) {

        if (!HotbarGeometry.accessoriesVisible())
            return;

        GuiGraphicsExtractor graphics = args.get(0);

        int x = args.get(1);
        int y = args.get(2);
        boolean textRight = args.get(3);
        String text = args.get(6);
        float scale = args.get(8);

        if (text == null || scale <= 0)
            return;

        var mc = Minecraft.getInstance();

        int w = graphics.guiWidth();
        int h = graphics.guiHeight();

        int textWidth = mc.font.width(text);

        int left = x + (textRight
            ? 0
            : (int) Math.floor((-1 - textWidth) * scale));

        int right = x + (int) Math.ceil(
            (textRight ? 17 + textWidth : 16) * scale
        );

        int bottom = y + (int) Math.ceil(16 * scale);

        HotbarGeometry.Bounds[] occupied = {
            HotbarGeometry.offhand(w, h),
            HotbarGeometry.inventory(w, h)
        };

        for (var slot : occupied) {

            if (slot == null)
                continue;

            boolean overlaps =
                left < slot.x() + slot.width()
                && right > slot.x()
                && y < slot.y() + slot.height()
                && bottom > slot.y();

            if (!overlaps)
                continue;

            if (!qmkraft$reported) {
                qmkraft$reported = true;

                sulcraft.qmkraft.core.diagnostics.Diagnostics.info(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.COMPATIBILITY, "[QMKraft/InventoryHUD] Hotbar counter collision detected"
                );
            }

            int shift = slot.x() < w / 2
                ? slot.x() - right - 2
                : slot.x() + slot.width() - left + 2;

            // If the outside edge has insufficient space,
            // leave the widget at its original position.
            if (left + shift < 0 || right + shift > w)
                return;

            args.set(1, x + shift);
            return;
        }
    }
}
