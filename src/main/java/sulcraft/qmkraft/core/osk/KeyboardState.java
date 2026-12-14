package sulcraft.qmkraft.core.osk;

public final class KeyboardState {
    private boolean shift;
    private boolean caps;

    public boolean shift() {
        return shift;
    }

    public boolean caps() {
        return caps;
    }

    public void reset() {
        shift = false;
        caps = false;
    }

    public boolean press(
        KeyboardLayout.Key key,
        KeyboardHost host
    ) {
        if (!host.available())
            return false;

        if ("SHIFT".equals(key.action())) {
            shift = !shift;
            return true;
        }

        if ("CAPS".equals(key.action())) {
            caps = !caps;
            return true;
        }

        if (key.action() != null) {
            return host.perform(
                KeyboardHost.Action.valueOf(key.action()),
                shift
            );
        }

        String text = key.text();

        if (text == null || text.isEmpty())
            return false;

        boolean letter = text.codePoints()
            .allMatch(Character::isLetter);

        boolean upper = letter ? shift ^ caps : shift;

        String output = upper && key.shifted() != null
            ? key.shifted()
            : text;

        boolean accepted = host.insertText(output);

        if (accepted)
            shift = false;

        return accepted;
    }
}
