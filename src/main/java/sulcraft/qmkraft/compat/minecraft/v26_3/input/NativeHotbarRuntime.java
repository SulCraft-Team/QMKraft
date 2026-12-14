package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import sulcraft.qmkraft.core.input.TouchRuntime;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import net.minecraft.client.Minecraft;

public final class NativeHotbarRuntime {

    private NativeHotbarRuntime() {}

    private record Contact(
        long device,
        long finger,
        long down
    ) {}

    private static final Map<Contact, Integer> selected =
        new HashMap<>();

    public static int slotAt(
        float x, float y,
        int width, int height
    ) {
        float left = width / 2 - 91;

        if (y < height - 22 || y >= height)
            return -1;

        if (x < left || x >= left + 182)
            return -1;

        return Math.min(8, (int) ((x - left) / 20));
    }

    private static final java.util.Set<Contact> inventoryContacts =
        new HashSet<>();

    public static void screenBoundary() {

        selected.clear();

        // Fingers crossing a GUI boundary remain consumed
        // until they are physically lifted.
        for (var finger : TouchRuntime.tracker().snapshot()) {
            inventoryContacts.add(new Contact(
                finger.deviceId(),
                finger.fingerId(),
                finger.downNanos()
            ));
        }
    }

    public static void clear() {
        selected.clear();

        inventoryContacts.removeIf(id ->
            TouchRuntime.tracker().snapshot().stream()
                .noneMatch(f ->
                    f.deviceId() == id.device()
                    && f.fingerId() == id.finger()
                    && f.downNanos() == id.down()
                )
        );
    }

    public static void update() {
        var mc = Minecraft.getInstance();

        if (!sulcraft.qmkraft.core.WidgetRuntime.hudVisibility().gameplayEnabled()) {
            screenBoundary();
            clear();
            return;
        }

        if (mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive()
                || mc.player.isSpectator()
                || mc.gui.hud.isHidden()) {
            clear();
            return;
        }

        var window = mc.getWindow();

        int w = window.getGuiScaledWidth();
        int h = window.getGuiScaledHeight();

        var down = new HashSet<Contact>();

        for (var finger : TouchRuntime.tracker().snapshot()) {
            var id = new Contact(
                finger.deviceId(),
                finger.fingerId(),
                finger.downNanos()
            );

            down.add(id);

            // Never reinterpret a GUI touch as a world
            // hotbar, offhand or inventory interaction.
            if (inventoryContacts.contains(id)
                    || NativeWorldGestureRuntime.blockedByScreen(finger)
                    || NativeWidgetRouting.owns(finger))
                continue;


            var offhand =
                sulcraft.qmkraft.compat.minecraft.v26_3
                    .layout.HotbarGeometry.offhand(w, h);

            if (offhand != null && offhand.contains(
                    finger.startX() * w,
                    finger.startY() * h
                )) {

                if (inventoryContacts.add(id)) {
                    boolean success = new NativeBindingBackend().tap(
                        "controlify:swap_hands"
                    );

                    sulcraft.qmkraft.core.diagnostics.Diagnostics.debug(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/Hotbar] Offhand swap="
                        + success
                    );
                }

                continue;
            }

            var inventory =
                sulcraft.qmkraft.compat.minecraft.v26_3
                    .layout.HotbarGeometry.inventory(w, h);

            if (inventory != null && inventory.contains(
                    finger.startX() * w,
                    finger.startY() * h
                )) {

                if (inventoryContacts.add(id)) {
                    boolean success = new NativeBindingBackend().tap(
                        "controlify:inventory"
                    );

                    sulcraft.qmkraft.core.diagnostics.Diagnostics.debug(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/Hotbar] Inventory requested="
                        + success
                    );
                }

                continue;
            }


            if (slotAt(
                    finger.startX() * w,
                    finger.startY() * h,
                    w, h
                ) < 0)
                continue;

            int slot = slotAt(
                finger.x() * w,
                finger.y() * h,
                w, h
            );

            if (slot < 0)
                continue;

            Integer previous = selected.put(id, slot);

            if (previous == null || previous != slot) {
                mc.player.getInventory().setSelectedSlot(slot);

                sulcraft.qmkraft.core.diagnostics.Diagnostics.debug(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/Hotbar] Selected " + (slot + 1)
                );
            }
        }

        selected.keySet().retainAll(down);
        inventoryContacts.retainAll(down);
    }
}
