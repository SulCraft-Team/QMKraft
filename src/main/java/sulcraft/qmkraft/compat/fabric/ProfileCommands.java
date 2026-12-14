package sulcraft.qmkraft.compat.fabric;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.network.chat.Component;

import sulcraft.qmkraft.core.profile.ProfileManager;

public final class ProfileCommands {
    private ProfileCommands() {}

    public static void register(ProfileManager manager) {
        ClientCommandRegistrationCallback.EVENT.register(
            (dispatcher, context) -> {
                var root = dispatcher.register(
                    ClientCommands.literal("qmkraft")
                        .then(
                            ClientCommands.literal("bindings")
                                .executes(command -> {
                                    try {
                                        var path = net.fabricmc.loader.api.FabricLoader
                                            .getInstance()
                                            .getConfigDir()
                                            .resolve("qmkraft")
                                            .resolve("bindings.txt");

                                        int count =
                                            sulcraft.qmkraft.compat.minecraft.v26_3.input
                                                .NativeWidgetRouting.enabled()
                                            ? sulcraft.qmkraft.compat.minecraft.v26_3.input
                                                .NativeBindingCatalogue.export(path)
                                            : sulcraft.qmkraft.compat.enhanced.v3_5_3.BindingCatalogue
                                                .export(path);

                                        command.getSource().sendFeedback(
                                            Component.literal(
                                                "Exported " + count
                                                + " bindings to " + path
                                            )
                                        );

                                        return 1;
                                    } catch (Exception e) {
                                        command.getSource().sendError(
                                            Component.literal(
                                                "Binding export failed: "
                                                + e.getMessage()
                                            )
                                        );

                                        return 0;
                                    }
                                })
                        )

                        .then(
                            ClientCommands.literal("reload")
                                .executes(command -> {
                                    try {
                                        manager.reload();

                                        command.getSource().sendFeedback(
                                            Component.literal(
                                                "QMKraft: profile reloaded."
                                            )
                                        );

                                        return 1;
                                    } catch (Exception e) {
                                        command.getSource().sendError(
                                            Component.literal(
                                                "QMKraft: "
                                                + e.getMessage()
                                            )
                                        );

                                        return 0;
                                    }
                                })
                        )
                );

                dispatcher.register(
                    ClientCommands.literal("sultouch")
                        .redirect(root)
                );
            }
        );
    }
}
