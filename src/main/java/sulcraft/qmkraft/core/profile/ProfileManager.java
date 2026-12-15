package sulcraft.qmkraft.core.profile;

import java.io.IOException;
import sulcraft.qmkraft.core.inputpack.InputPackRepository;
import sulcraft.qmkraft.core.inputpack.FactoryInputPack;
import java.nio.file.Path;

import sulcraft.qmkraft.core.WidgetRuntime;

public final class ProfileManager {
    private final ProfileStore store;

    private String activeId = FactoryInputPack.ID;
    private String activeLayout = "gameplay";

    private final SelectionStore selectionStore;

    public ProfileManager(
        ProfileStore store,
        SelectionStore selectionStore
    ) {
        this.store = store;
        this.selectionStore = selectionStore;
    }

    public InputPackRepository repository() {
        return store.repository();
    }

    public Path inputpackDirectory() {
        return store.directory();
    }

    public sulcraft.qmkraft.core.inputpack.InputPackRepository
        inputpacks() {

        return store.repository();
    }

    public void restoreSelection() throws IOException {
        var selection = selectionStore.load();
        activate(store.startupId(selection.id(), selection.layout()), selection.layout());
    }

    public void select(String id, String layout)
        throws IOException {

        var prepared = prepareActivation(id, layout);

        selectionStore.save(id, layout);

        commitActivation(prepared, id, layout);
    }

    public String activeId() {
        return activeId;
    }

    public String activeLayout() {
        return activeLayout;
    }

    private WidgetRuntime.PreparedActivation prepareActivation(
        String id, String layout
    ) throws IOException {

        if (WidgetRuntime.registry().hasClaims()) {
            throw new IllegalStateException(
                "Release active touchscreen buttons first."
            );
        }

        return WidgetRuntime.prepare(
            store.load(id), layout
        );
    }

    private void commitActivation(
        WidgetRuntime.PreparedActivation prepared,
        String id,
        String layout
    ) {
        WidgetRuntime.commit(prepared);

        activeId = id;
        activeLayout = layout;
    }

    public void activate(String id, String layout)
        throws IOException {

        commitActivation(
            prepareActivation(id, layout),
            id, layout
        );
    }

    public java.util.List<ProfileStore.ProfileEntry>
        listProfiles() throws IOException {

        return store.listProfiles();
    }

    public String activeName() throws IOException {
        return store.load(activeId).name();
    }

    public String createProfile(String name)
        throws IOException {

        String id = java.util.UUID.randomUUID().toString();

        var profile = new ProfileDefinition(
            1,
            id,
            name,
            java.util.Map.of(
                "gameplay",
                new ProfileDefinition.Layout(
                    java.util.List.of()
                )
            )
        );

        store.repository().create(profile);
        return id;
    }

    public String duplicateProfile(
        String sourceId,
        String name
    ) throws IOException {

        var original = store.load(sourceId);
        String id = java.util.UUID.randomUUID().toString();

        var copy = new ProfileDefinition(
            original.schemaVersion(),
            id,
            name,
            original.layouts(),
            original.actionSounds(),
            original.gestureDefaults(),
            original.defaultVisibility()
        );

        store.repository().duplicate(sourceId, copy);
        return id;
    }

    public void renameProfile(String id, String name)
        throws IOException {

        var entry = store.repository().find(id);

        if (entry.source().kind()
                == sulcraft.qmkraft.core.inputpack
                    .InputPackSource.Kind.DIRECTORY) {
            store.repository().rename(id, name);
            return;
        }

        var original = store.load(id);

        var renamed = new ProfileDefinition(
            original.schemaVersion(),
            original.id(),
            name,
            original.layouts(),
            original.actionSounds(),
            original.gestureDefaults(),
            original.defaultVisibility()
        );

        store.save(renamed, true);
    }

    public String readActiveJson() throws IOException {
        return store.readJson(activeId);
    }

    private ProfileDefinition validateDraft(String json)
        throws IOException {

        var profile = store.parseJson(json);

        if (!activeId.equals(profile.id())) {
            throw new IOException(
                "Profile ID cannot be changed in the editor"
            );
        }

        if (!profile.layouts().containsKey(activeLayout)) {
            throw new IOException(
                "Active layout is missing: " + activeLayout
            );
        }

        return profile;
    }

    public void validateJson(String json) throws IOException {
        validateDraft(json);
    }

    public String formatJson(String json) throws IOException {
        return store.formatJson(validateDraft(json));
    }

    public void saveAndApplyJson(String json)
        throws IOException {

        if (WidgetRuntime.registry().hasClaims()) {
            throw new IllegalStateException(
                "Release active touchscreen buttons first."
            );
        }

        var profile = validateDraft(json);

        var prepared = WidgetRuntime.prepare(
            profile, activeLayout
        );

        store.save(profile, true);
        WidgetRuntime.commit(prepared);
    }

    public void reload() throws IOException {
        activate(activeId, activeLayout);
    }

    public void exportProfile(Path destination)
        throws IOException {

        store.exportProfile(activeId, destination);
    }

    public ProfileDefinition importProfile(
        Path source,
        String newId
    ) throws IOException {

        return store.importProfile(source, newId);
    }

    public void duplicate(String newId)
        throws IOException {

        var original = store.load(activeId);

        var copy = new ProfileDefinition(
            original.schemaVersion(),
            newId,
            original.name() + " (copy)",
            original.layouts(),
            original.actionSounds(),
            original.gestureDefaults(),
            original.defaultVisibility()
        );

        store.save(copy, false);
    }
}
