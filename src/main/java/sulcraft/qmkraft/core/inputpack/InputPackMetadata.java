package sulcraft.qmkraft.core.inputpack;

import java.util.List;

public record InputPackMetadata(
    int packFormat,
    String id,
    String name,
    String description,
    List<String> authors,
    String version
) {
    public static final int CURRENT_FORMAT = 1;

    public InputPackMetadata {
        description = description == null ? "" : description;
        authors = authors == null ? List.of() : List.copyOf(authors);
        version = version == null ? "" : version;
    }

    public boolean compatible() {
        return packFormat == CURRENT_FORMAT;
    }
}
