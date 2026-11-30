package sulcraft.sultouchbuttons.compat.minecraft.v26_3;

import java.util.Set;

import net.minecraft.client.Minecraft;

import sulcraft.sultouchbuttons.core.action.ActionProvider;

public final class MinecraftActionProvider
        implements ActionProvider {

    private static final Set<String> ACTIONS = Set.of(
        "tick/freeze_toggle",
        "tick/step",
        "tick/query",
        "tick/sprint",
        "tick/rate_20"
    );

    @Override
    public boolean supports(String action) {
        return ACTIONS.contains(action);
    }

    private boolean frozen() {
        var level = Minecraft.getInstance().level;

        return level != null
            && level.tickRateManager().isFrozen();
    }

    private String command(String action) {
        return switch (action) {
            case "tick/freeze_toggle" ->
                frozen() ? "tick unfreeze" : "tick freeze";

            case "tick/step" -> "tick step 1";
            case "tick/query" -> "tick query";
            case "tick/sprint" -> "tick sprint 20";
            case "tick/rate_20" -> "tick rate 20";

            default -> null;
        };
    }

    private boolean commandAvailable(String command) {
        var connection = Minecraft.getInstance().getConnection();

        if (connection == null || command == null)
            return false;

        com.mojang.brigadier.tree.CommandNode<?> node = connection.getCommands().getRoot();

        String[] parts = command.split(" ");

        for (int i = 0; i < Math.min(2, parts.length); i++) {
            node = node.getChild(parts[i]);

            if (node == null) return false;
        }

        return true;
    }

    @Override
    public boolean isAvailable(String action) {
        var mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null)
            return false;

        if (!supports(action)) return false;

        if ("tick/step".equals(action) && !frozen())
            return false;

        return commandAvailable(command(action));
    }

    @Override
    public void execute(String action) {
        if (!isAvailable(action)) return;

        var connection = Minecraft.getInstance().getConnection();

        if (connection != null)
            connection.sendCommand(command(action));
    }

    @Override
    public boolean isActive(String action) {
        return "tick/freeze_toggle".equals(action)
            && frozen();
    }
}
