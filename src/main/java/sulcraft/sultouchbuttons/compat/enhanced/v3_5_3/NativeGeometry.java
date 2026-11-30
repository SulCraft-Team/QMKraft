package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3;

import java.lang.reflect.Constructor;

public final class NativeGeometry {
    private static Constructor<?> constructor;

    private NativeGeometry() {}

    public static Object createBox(
        Object original,
        int x,
        int y,
        int unit
    ) {
        try {
            if (constructor == null) {
                constructor = original.getClass()
                    .getDeclaredConstructor(
                        int.class, int.class, int.class
                    );

                constructor.setAccessible(true);
            }

            return constructor.newInstance(x, y, unit);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                "Cannot construct Enhanced button geometry", e
            );
        }
    }
}
