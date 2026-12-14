package sulcraft.qmkraft.core.viewport;

public final class GuiViewport {
    private GuiViewport() {}

    public static int upwardOffset(
            boolean keyboardVisible,
            int fieldBottom,
            int keyboardTop,
            int padding) {

        if (!keyboardVisible)
            return 0;

        return Math.max(
            0,
            fieldBottom + Math.max(0, padding) - keyboardTop
        );
    }

    public static double toContentY(
            double screenY, int upwardOffset) {
        return screenY + upwardOffset;
    }

    public static double toScreenY(
            double contentY, int upwardOffset) {
        return contentY - upwardOffset;
    }
}
