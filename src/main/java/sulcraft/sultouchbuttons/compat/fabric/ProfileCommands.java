package sulcraft.sultouchbuttons.compat.fabric;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.network.chat.Component;

import sulcraft.sultouchbuttons.core.profile.ProfileManager;

public final class ProfileCommands {
    private ProfileCommands() {}

    public static void register(ProfileManager manager) {
        ClientCommandRegistrationCallback.EVENT.register(
            (dispatcher, context) -> {
                dispatcher.register(
                    ClientCommands.literal("sultouch")
                        .then(
                            ClientCommands.literal("reload")
                                .executes(command -> {
                                    try {
                                        manager.reload();

                                        command.getSource().sendFeedback(
                                            Component.literal(
                                                "SulTouchButtons: profile reloaded."
                                            )
                                        );

                                        return 1;
                                    } catch (Exception e) {
                                        command.getSource().sendError(
                                            Component.literal(
                                                "SulTouchButtons: "
                                                + e.getMessage()
                                            )
                                        );

                                        return 0;
                                    }
                                })
                        )
                );
            }
        );
    }
}
