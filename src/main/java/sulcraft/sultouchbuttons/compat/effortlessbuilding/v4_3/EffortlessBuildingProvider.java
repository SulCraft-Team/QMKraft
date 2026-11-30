package sulcraft.sultouchbuttons.compat.effortlessbuilding.v4_3;

import java.util.Locale;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import nl.requios.effortlessbuilding.buildmode.BuildModes;
import nl.requios.effortlessbuilding.buildmode.BuildModeEnum;
import nl.requios.effortlessbuilding.buildmode.ModeOptions;
import nl.requios.effortlessbuilding.buildmode.ModeOptions.ActionEnum;
import nl.requios.effortlessbuilding.network.PacketHandler;
import nl.requios.effortlessbuilding.network.BuildModeHintC2SPacket;
import nl.requios.effortlessbuilding.network.UndoPacket;
import nl.requios.effortlessbuilding.network.RedoPacket;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import sulcraft.sultouchbuttons.core.action.ActionProvider;

public final class EffortlessBuildingProvider
        implements ActionProvider {

    private static final Set<ActionEnum> OPTIONS = Set.of(
        ActionEnum.UNDO,
        ActionEnum.REDO,
        ActionEnum.CYCLE_REPLACE_MODE,
        ActionEnum.NORMAL_SPEED,
        ActionEnum.FAST_SPEED,
        ActionEnum.FULL,
        ActionEnum.HOLLOW,
        ActionEnum.CUBE_FULL,
        ActionEnum.CUBE_HOLLOW,
        ActionEnum.CUBE_SKELETON,
        ActionEnum.SHORT_EDGE,
        ActionEnum.LONG_EDGE,
        ActionEnum.THICKNESS_1,
        ActionEnum.THICKNESS_3,
        ActionEnum.THICKNESS_5,
        ActionEnum.CIRCLE_START_CORNER,
        ActionEnum.CIRCLE_START_CENTER
    );

    private BuildModeEnum mode(String action) {
        if (!action.startsWith("mode/")) return null;

        try {
            return BuildModeEnum.valueOf(
                action.substring(5).toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private ActionEnum option(String action) {
        if (!action.startsWith("option/")) return null;

        try {
            var value = ActionEnum.valueOf(
                action.substring(7).toUpperCase(Locale.ROOT)
            );

            return OPTIONS.contains(value) ? value : null;

        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public boolean supports(String action) {
        return mode(action) != null || option(action) != null;
    }

    @Override
    public boolean isAvailable(String action) {
        var mc = Minecraft.getInstance();

        if (mc.player == null || mc.getConnection() == null)
            return false;

        if (!ClientPlayNetworking.canSend(
                BuildModeHintC2SPacket.TYPE))
            return false;

        var option = option(action);

        if (option == ActionEnum.UNDO)
            return ClientPlayNetworking.canSend(UndoPacket.TYPE);

        if (option == ActionEnum.REDO)
            return ClientPlayNetworking.canSend(RedoPacket.TYPE);

        return supports(action);
    }

    @Override
    public void execute(String action) {
        var player = Minecraft.getInstance().player;

        if (player == null) return;

        var mode = mode(action);

        if (mode != null) {
            BuildModes.CLIENT.setBuildMode(mode);

            if (mode != BuildModeEnum.DISABLED) {
                PacketHandler.sendToServer(
                    new BuildModeHintC2SPacket()
                );
            }

            player.sendOverlayMessage(
                Component.translatable(mode.getNameKey())
            );

            return;
        }

        var option = option(action);

        if (option != null) {
            ModeOptions.performAction(player, option);
        }
    }

    @Override
    public boolean isActive(String action) {
        var mode = mode(action);

        if (mode != null) {
            return BuildModes.CLIENT.getBuildMode() == mode;
        }

        var option = option(action);

        if (option == null) return false;

        return switch (option) {
            case NORMAL_SPEED, FAST_SPEED ->
                ModeOptions.getBuildSpeed() == option;

            case FULL, HOLLOW ->
                ModeOptions.getFill() == option;

            case CUBE_FULL, CUBE_HOLLOW, CUBE_SKELETON ->
                ModeOptions.getCubeFill() == option;

            case SHORT_EDGE, LONG_EDGE ->
                ModeOptions.getRaisedEdge() == option;

            case THICKNESS_1, THICKNESS_3, THICKNESS_5 ->
                ModeOptions.getLineThickness() == option;

            case CIRCLE_START_CORNER, CIRCLE_START_CENTER ->
                ModeOptions.getCircleStart() == option;

            default -> false;
        };
    }
}
