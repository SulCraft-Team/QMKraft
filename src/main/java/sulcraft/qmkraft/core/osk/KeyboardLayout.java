package sulcraft.qmkraft.core.osk;

import java.util.List;

public record KeyboardLayout(
    int schemaVersion,
    String id,
    String name,
    List<List<Key>> rows
) {
    public record Key(
        String label,
        String text,
        String shifted,
        String action,
        float width
    ) {}
}
