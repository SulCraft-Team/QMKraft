package sulcraft.qmkraft.core.osk;

public final class KeyboardState {
    private boolean shift;
    private boolean caps;
    private boolean ctrl;
    private boolean alt;

    public boolean ctrl() {
        return ctrl;
    }

    public boolean alt() {
        return alt;
    }

    public boolean shift() {
        return shift;
    }

    public boolean caps() {
        return caps;
    }

    public void reset() {
        shift = false;
        caps = false;
        ctrl = false;
        alt = false;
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

        if ("CTRL".equals(key.action())) {
            ctrl = !ctrl;
            return true;
        }

        if ("ALT".equals(key.action())) {
            alt = !alt;
            return true;
        }

        if (key.action() != null) {
            boolean accepted = host.perform(
                KeyboardHost.Action.valueOf(key.action()),
                shift, ctrl, alt
            );

            ctrl = false;
            alt = false;
            return accepted;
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

        boolean accepted;

        if (ctrl || alt) {
            accepted = host.shortcut(
                text, shift, ctrl, alt
            );
            ctrl = false;
            alt = false;
        } else {
            accepted = host.insertText(output);
        }

        if (accepted)
            shift = false;

        return accepted;
    }
}
