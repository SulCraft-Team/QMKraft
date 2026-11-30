package sulcraft.sultouchbuttons.core.profile;

import java.io.IOException;
import java.nio.file.Path;

import sulcraft.sultouchbuttons.core.WidgetRuntime;

public final class ProfileManager {
    private final ProfileStore store;

    private String activeId = "default";
    private String activeLayout = "gameplay";

    public ProfileManager(ProfileStore store) {
        this.store = store;
    }

    public String activeId() {
        return activeId;
    }

    public String activeLayout() {
        return activeLayout;
    }

    public void activate(String id, String layout)
        throws IOException {

        if (WidgetRuntime.registry().hasClaims()) {
            throw new IllegalStateException(
                "Release active touchscreen buttons first."
            );
        }

        var profile = store.load(id);

        WidgetRuntime.activate(profile, layout);

        activeId = id;
        activeLayout = layout;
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

        store.save(profile, false);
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
            original.layouts()
        );

        store.save(copy, false);
        return id;
    }

    public void renameProfile(String id, String name)
        throws IOException {

        var original = store.load(id);

        var renamed = new ProfileDefinition(
            original.schemaVersion(),
            original.id(),
            name,
            original.layouts()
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

        store.save(profile, true);
        WidgetRuntime.activate(profile, activeLayout);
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
            original.layouts()
        );

        store.save(copy, false);
    }
}
