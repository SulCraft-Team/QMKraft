package sulcraft.qmkraft.compat.salt.v0_1_2;

import org.spongepowered.asm.mixin.Mixins;

import java.lang.reflect.Field;
import java.util.List;

final class TuckedGuidePatch {

    private static final String CONFIG =
        "salts_inventory_controlify.mixins.json";

    private static final String TARGET =
        "TuckedInGameGuideMixin";

    private TuckedGuidePatch() {}

    static void apply() {
        System.out.println(
            "[QMKraft/Salt] Checking compatibility patch..."
        );

        try {
            for (var config : Mixins.getConfigs()) {

                if (!CONFIG.equals(config.getName())) {
                    continue;
                }

                Object internal = config.getConfig();

                Field prepared = internal.getClass()
                    .getDeclaredField("prepared");

                prepared.setAccessible(true);

                if (prepared.getBoolean(internal)) {
                    throw new IllegalStateException(
                        "Salt's Mixins already prepared"
                    );
                }

                Field field = internal.getClass()
                    .getDeclaredField("mixinClassesClient");

                field.setAccessible(true);

                List<?> entries = (List<?>) field.get(internal);

                if (!entries.remove(TARGET)) {
                    throw new IllegalStateException(
                        "Target Mixin not found: " + TARGET
                    );
                }

                System.out.println(
                    "[QMKraft/Salt] Suppressed " + TARGET
                );

                return;
            }

            throw new IllegalStateException(
                "Salt's Mixin configuration is no longer pending"
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                "[QMKraft/Salt] Compatibility patch failed", e
            );
        }
    }
}
