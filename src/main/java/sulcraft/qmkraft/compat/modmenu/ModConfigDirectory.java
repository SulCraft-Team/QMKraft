package sulcraft.qmkraft.compat.modmenu;

import java.util.*;

import com.terraformersmc.modmenu.ModMenu;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import sulcraft.qmkraft.core.WidgetDefinition;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.action.ActionProvider;
import sulcraft.qmkraft.core.collection.CollectionProvider;

public final class ModConfigDirectory
        implements CollectionProvider, ActionProvider {

    private static final int PAGE_SIZE = 8;

    private record Entry(String id, String name) {}

    private List<Entry> entries = List.of();
    private int page;

    @Override
    public void reset() {
        page = 0;

        entries = FabricLoader.getInstance().getAllMods()
            .stream()
            .map(mod -> mod.getMetadata())
            .filter(meta -> ModMenu.hasConfigScreen(meta.getId()))
            .map(meta -> new Entry(meta.getId(), meta.getName()))
            .sorted(
                Comparator.comparing(
                    Entry::name, String.CASE_INSENSITIVE_ORDER
                ).thenComparing(Entry::id)
            )
            .toList();
    }

    private WidgetDefinition button(
        String id, String label, String action,
        float x, float y, float width
    ) {
        return new WidgetDefinition(
            id, label, "modmenu:" + action, "tap",
            x, y, width, 0.065f, 0.65f, "provider"
        );
    }

    @Override
    public List<WidgetDefinition> widgets() {
        var result = new ArrayList<WidgetDefinition>();

        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, entries.size());

        for (int i = start; i < end; i++) {
            var entry = entries.get(i);
            int slot = i - start;

            result.add(button(
                "config_" + entry.id(),
                entry.name(),
                "config/" + entry.id(),
                0.015f + (slot % 2) * 0.19f,
                0.115f + (slot / 2) * 0.075f,
                0.26f
            ));
        }

        if (page > 0) {
            result.add(button(
                "config_previous", "Previous",
                "previous", 0.015f, 0.425f, 0.14f
            ));
        }

        if (end < entries.size()) {
            result.add(button(
                "config_next", "Next",
                "next", 0.205f, 0.425f, 0.14f
            ));
        }

        return List.copyOf(result);
    }

    @Override
    public boolean supports(String action) {
        return action.equals("previous")
            || action.equals("next")
            || action.startsWith("config/");
    }

    @Override
    public boolean isAvailable(String action) {
        if (action.equals("previous")) return page > 0;

        if (action.equals("next"))
            return (page + 1) * PAGE_SIZE < entries.size();

        return action.startsWith("config/")
            && ModMenu.hasConfigScreen(action.substring(7));
    }

    @Override
    public void execute(String action) {
        if (!isAvailable(action)) return;

        if (action.equals("previous") || action.equals("next")) {
            page += action.equals("next") ? 1 : -1;
            WidgetRuntime.refreshCollections();
            return;
        }

        var minecraft = Minecraft.getInstance();

        var screen = ModMenu.getConfigScreen(
            action.substring(7), minecraft.gui.screen()
        );

        if (screen != null)
            minecraft.gui.setScreen(screen);
    }

    @Override
    public boolean isActive(String action) {
        return false;
    }
}
