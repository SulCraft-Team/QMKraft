package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import java.util.*;
import sulcraft.qmkraft.core.settings.GeneratedGrid;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

import sulcraft.qmkraft.core.WidgetDefinition;
import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.core.action.ActionProvider;
import sulcraft.qmkraft.core.collection.CollectionProvider;

public final class ModKeybindingDirectory
        implements CollectionProvider, ActionProvider {

    private List<Integer> pageStarts() {
        var labels = selected == null
            ? groups.stream().map(Group::name).toList()
            : selected.entries().stream().map(Entry::label).toList();

        return sulcraft.qmkraft.compat.minecraft.v26_3
            .layout.WidgetLayout.pageStarts(labels);
    }

    private record Entry(String id, String label) {}

    private record Group(
        String id,
        String name,
        List<Entry> entries
    ) {}

    private List<Group> groups = List.of();

    private Group selected;
    private int groupPage;
    private int keyPage;

    @Override
    public void reset() {
        selected = null;
        groupPage = 0;
        keyPage = 0;

        var mc = Minecraft.getInstance();

        if (mc.options == null) {
            groups = List.of();
            return;
        }

        var entries = new LinkedHashMap<
            String, List<Entry>
        >();

        var names = new HashMap<String, String>();

        var loader = FabricLoader.getInstance();

        for (KeyMapping key : mc.options.keyMappings) {

            var category = key.getCategory();

            // Debug shortcuts have additional keyboard
            // handling and need their own native adapter.
            if (category.equals(KeyMapping.Category.DEBUG))
                continue;

            String namespace =
                category.id().getNamespace();

            var mod = loader.getModContainer(namespace);

            String groupId;
            String groupName;

            String externalOwner = null;

            String categoryId = category.id().toString();

            if (categoryId.startsWith("malilib:external.")) {
                try {
                    externalOwner = new String(
                        HexFormat.of().parseHex(
                            categoryId.substring(
                                "malilib:external.".length()
                            )
                        ),
                        java.nio.charset.StandardCharsets.UTF_8
                    );
                } catch (IllegalArgumentException ignored) {}
            }

            // DniBilam's legacy adjacent-placement mapping.
            if (key.getName().equals(
                    "MaLiLib: Adjacent Placement (Toggle)")) {
                externalOwner = "Tweakeroo";
            }

            if (externalOwner != null) {

                var owner = loader.getModContainer(
                    externalOwner.toLowerCase(Locale.ROOT)
                );

                groupId = owner.isPresent()
                    ? owner.get().getMetadata().getId()
                    : "malilib:" + externalOwner;

                groupName = owner.isPresent()
                    ? owner.get().getMetadata().getName()
                    : externalOwner;

            } else if (mod.isPresent()) {
                groupId = namespace;

                groupName = mod.get()
                    .getMetadata().getName();
            } else {
                groupId = category.id().toString();

                groupName = category.label().getString();
            }

            names.put(groupId, groupName);

            entries.computeIfAbsent(
                groupId, ignored -> new ArrayList<>()
            ).add(new Entry(
                key.getName(),
                Component.translatable(
                    key.getName()
                ).getString()
            ));
        }

        var result = new ArrayList<Group>();

        entries.forEach((id, keys) -> {

            keys.sort(
                Comparator.comparing(
                    Entry::label,
                    String.CASE_INSENSITIVE_ORDER
                ).thenComparing(Entry::id)
            );

            result.add(new Group(
                id, names.get(id), List.copyOf(keys)
            ));
        });

        result.sort(
            Comparator.comparing(
                Group::name,
                String.CASE_INSENSITIVE_ORDER
            ).thenComparing(Group::id)
        );

        groups = List.copyOf(result);

        Diagnostics.info(Category.COMPATIBILITY, "[QMKraft/Keybinds] Discovered "
            + groups.size() + " groups");

        for (var group : groups) {
            Diagnostics.info(Category.COMPATIBILITY, "[QMKraft/Keybinds] "
                + group.name() + ": "
                + group.entries().size() + " bindings");
        }
    }

    private WidgetDefinition button(
        String id, String label, String action,
        String type, float x, float y, float width
    ) {
        return new WidgetDefinition(
            "keydir_" + id,
            label, action, "tap",
            x, y, width, 0.06f,
            0.65f, type
        );
    }

    private WidgetDefinition nav(
        String id, String label,
        float x, float y, float width
    ) {
        return button(
            id, label, "keydirectory:" + id,
            "provider", x, y, width
        );
    }

    private float buttonWidth() {
        var window = Minecraft.getInstance().getWindow();

        float aspect =
            (float) window.getGuiScaledWidth()
            / Math.max(1, window.getGuiScaledHeight());

        return Math.min(0.26f, 0.18f * aspect);
    }

    @Override
    public List<WidgetDefinition> widgets() {
        var result = new ArrayList<WidgetDefinition>();

        float width = buttonWidth();

        int size = selected == null
            ? groups.size()
            : selected.entries().size();

        int page = selected == null
            ? groupPage
            : keyPage;

        var starts = pageStarts();

        page = Math.min(page, starts.size() - 1);

        if (selected == null)
            groupPage = page;
        else
            keyPage = page;

        int start = starts.get(page);

        int end = page + 1 < starts.size()
            ? starts.get(page + 1)
            : size;

        for (int i = start; i < end; i++) {
            int slot = i - start;

            float x = 0.015f + (slot % 2) * 0.19f;
            float y = 0.235f + (slot / 2) * 0.07f;

            if (selected == null) {

                var group = groups.get(i);

                result.add(nav(
                    "open/" + i,
                    group.name(),
                    x, y, width
                ));

            } else {

                var key = selected.entries().get(i);

                result.add(button(
                    "binding_" + key.id(),
                    key.label(),
                    "keybinding:" + key.id(),
                    "binding",
                    x, y, width
                ));
            }
        }

        if (page > 0) {
            result.add(nav(
                "previous",
                "Previous",
                0.015f, 0.525f, width
            ));
        }

        if (end < size) {
            result.add(nav(
                "next",
                "Next " + (page + 1)
                    + "/" + starts.size(),
                0.205f, 0.525f, width
            ));
        }


        result.add(nav(
            "grid", GeneratedGrid.label(),
            0.015f, 0.595f, width
        ));

        return List.copyOf(result);
    }

    @Override
    public boolean supports(String action) {
        return action.equals("grid")
            || action.equals("previous")
            || action.equals("next")
            || action.equals("groups")
            || action.startsWith("open/");
    }

    @Override
    public boolean isAvailable(String action) {

        if (action.equals("grid"))
            return GeneratedGrid.editable();


        int page = selected == null
            ? groupPage : keyPage;

        int size = selected == null
            ? groups.size()
            : selected.entries().size();

        if (action.equals("previous"))
            return page > 0;

        if (action.equals("next"))
            return page + 1 < pageStarts().size();

        if (action.equals("groups"))
            return selected != null;

        if (action.startsWith("open/")) {
            try {
                int index = Integer.parseInt(
                    action.substring(5)
                );

                return selected == null
                    && index >= 0
                    && index < groups.size();

            } catch (NumberFormatException ignored) {
                return false;
            }
        }

        return false;
    }

    @Override
    public void execute(String action) {
        if (!isAvailable(action)) return;

        if (action.equals("grid")) {
            GeneratedGrid.toggle();
            WidgetRuntime.refreshCollections();
            return;
        }

        if (action.startsWith("open/")) {

            selected = groups.get(
                Integer.parseInt(action.substring(5))
            );

            keyPage = 0;

        } else if (action.equals("groups")) {

            selected = null;
            keyPage = 0;

        } else {

            int delta = action.equals("next") ? 1 : -1;

            if (selected == null)
                groupPage += delta;
            else
                keyPage += delta;
        }

        WidgetRuntime.refreshCollections();
    }

    @Override
    public boolean handlesNavigation(String target) {
        return selected != null
            && (target.equals("@back")
                || target.equals("@parent"));
    }

    @Override
    public void navigate(String target) {
        if (handlesNavigation(target))
            execute("groups");
    }

    @Override
    public boolean isActive(String action) {
        return false;
    }
}
