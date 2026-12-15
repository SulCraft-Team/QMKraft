package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import sulcraft.qmkraft.core.input.TouchRuntime;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.component.DataComponents;

import sulcraft.qmkraft.core.input.WorldGestureTracker;
import sulcraft.qmkraft.core.input.TouchTracker;
import sulcraft.qmkraft.core.settings.InputSettings;
import sulcraft.qmkraft.core.settings.InputSettings.Option;
import sulcraft.qmkraft.core.gesture.GesturePolicy;
import sulcraft.qmkraft.core.gesture.MiningGesture;

import sulcraft.qmkraft.compat.minecraft.v26_3.gesture.HeldItemClassifier;
import sulcraft.qmkraft.compat.minecraft.v26_3.gesture.TargetInteractionPolicy;
import sulcraft.qmkraft.compat.minecraft.v26_3.gesture.FoodEligibility;

public final class NativeWorldGestureRuntime {

    private NativeWorldGestureRuntime() {}

    private static final boolean TRACE =
        Boolean.getBoolean("qmkraft.worldGestureTrace");

    private static final boolean NATIVE =
        Boolean.parseBoolean(
            System.getProperty(
                "qmkraft.nativeWorldGestures", "true"
            )
        );

    private static boolean live;
    private static String heldAction;
    private static boolean mining;
    private static InteractionHand foodHand;

    private static HeldItemClassifier.Selection selection;

    private static final WorldGestureTracker GESTURES =
        new WorldGestureTracker(
            300_000_000L,
            0.02f,
            NativeWorldGestureRuntime::decide
        );

    private record ScreenContact(
        long device,
        long finger,
        long down
    ) {
        static ScreenContact of(TouchTracker.Finger finger) {
            return new ScreenContact(
                finger.deviceId(),
                finger.fingerId(),
                finger.downNanos()
            );
        }
    }

    private static java.util.Set<ScreenContact> screenContacts =
        java.util.Set.of();

    public static boolean blockedByScreen(
        TouchTracker.Finger finger
    ) {
        return screenContacts.contains(
            ScreenContact.of(finger)
        );
    }

    public static void screenBoundary() {
        NativeWidgetRouting.reset();

        var contacts =
            TouchRuntime.tracker().discardScreenEvents();

        var blocked =
            new java.util.HashSet<ScreenContact>();

        for (var finger : contacts) {
            blocked.add(ScreenContact.of(finger));
        }

        screenContacts = java.util.Set.copyOf(blocked);

        GESTURES.cancel();

        if (live) {
            release(true);
        }

        NativeWorldActions.clear();

        if (TRACE) {
            sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/WorldGesture] Screen boundary; "
                + "quarantined contacts=" + blocked.size()
            );
        }
    }

    public static boolean live() {
        return live;
    }

    public static void legacyTapMode(boolean enabled) {
        var settings = InputSettings.current();

        boolean next = NATIVE
            && sulcraft.qmkraft.core.WidgetRuntime
                .hudVisibility().gameplayEnabled()
            && enabled
            && settings.get(Option.CROSSHAIR)
            && settings.get(Option.ADAPTIVE);

        setLive(next);
    }

    private static void setLive(boolean next) {
        if (next == live)
            return;

        screenBoundary();
        CameraBoundary.advance();
        NativeWorldActions.clear();
        MiningGesture.end();

        heldAction = null;
        foodHand = null;
        selection = null;
        mining = false;

        live = next;

        sulcraft.qmkraft.core.diagnostics.Diagnostics.info(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/WorldGesture] Native output "
            + (live ? "enabled" : "disabled")
        );
    }

    private static void release(boolean cancel) {
        NativeWorldActions.setDown("key.attack", false);
        NativeWorldActions.setDown("key.use", false);

        if (cancel)
            NativeWorldActions.clear();

        MiningGesture.end();

        heldAction = null;
        foodHand = null;
        selection = null;
        mining = false;
    }

    private static void click(String key) {
        NativeWorldActions.tap(key);
        NativeWorldActions.setDown(key, false);
    }

    private static void decide(
        WorldGestureTracker.Decision decision
    ) {
        if (TRACE) {
            sulcraft.qmkraft.core.diagnostics.Diagnostics.trace(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/WorldGesture] " + decision.transition()
            );
        }

        if (!live)
            return;

        var mc = Minecraft.getInstance();
        var player = mc.player;

        if (player == null) {
            release(true);
            return;
        }

        switch (decision.transition()) {
            case LAND -> {
                selection = HeldItemClassifier.select(player);
            }

            case TAP -> {
                var preference = TargetInteractionPolicy.tap(
                    player, mc.hitResult
                );

                String key;

                if (preference ==
                        TargetInteractionPolicy.Preference.USE) {
                    key = "key.use";
                } else if (preference ==
                        TargetInteractionPolicy.Preference.ATTACK) {
                    key = "key.attack";
                } else if (selection != null
                        && selection.mode() ==
                            GesturePolicy.Mode.HOLD_USE
                        && selection.foodHand() == null) {
                    key = "key.attack";
                } else {
                    key = mc.hitResult != null
                        && mc.hitResult.getType() ==
                            HitResult.Type.ENTITY
                        ? "key.attack"
                        : "key.use";
                }

                click(key);
                release(false);
            }

            case HOLD -> {
                selection = HeldItemClassifier.select(player);
                foodHand = selection.foodHand();

                if (selection.mode() ==
                        GesturePolicy.Mode.HOLD_USE) {

                    heldAction = "key.use";

                } else if (mc.hitResult != null
                        && mc.hitResult.getType() ==
                            HitResult.Type.BLOCK) {

                    heldAction = "key.attack";
                    mining = true;
                    MiningGesture.update(true);

                } else if (mc.hitResult != null
                        && mc.hitResult.getType() ==
                            HitResult.Type.ENTITY) {

                    click("key.attack");
                }
            }

            case LOOK, RELEASE -> release(false);

            case CANCEL -> release(true);
        }
    }

    public static boolean allowsCamera(
        TouchTracker.Finger finger
    ) {
        if (!sulcraft.qmkraft.core.WidgetRuntime.hudVisibility().gameplayEnabled()
                || blockedByScreen(finger))
            return false;

        if (!live || !GESTURES.owns(finger))
            return true;

        if (GESTURES.phase() ==
                WorldGestureTracker.Phase.PENDING)
            return false;

        if (mining) {
            return InputSettings.current()
                .get(Option.MINING_DRAG);
        }

        return true;
    }

    public static void update() {
        var mc = Minecraft.getInstance();

        if (!sulcraft.qmkraft.compat.enhanced
                .EnhancedPresence.supported()) {

            setLive(
                NATIVE
                && TouchRuntime.ready()
                && InputSettings.current().get(Option.WORLD_GESTURES)
                && sulcraft.qmkraft.core.WidgetRuntime
                    .hudVisibility().gameplayEnabled()
                && mc.player != null
                && mc.gui.screen() == null
                && mc.isWindowActive()
            );
        }

        var events =
            TouchRuntime.tracker().drainEvents();

        if (!sulcraft.qmkraft.core.WidgetRuntime.hudVisibility().gameplayEnabled()
                || mc.player == null
                || mc.gui.screen() != null
                || !mc.isWindowActive()) {

            for (var event : events) {
                boolean widgetOwned =
                    NativeWidgetRouting.route(event);

                HudModeTransitions.update();

                var hud = sulcraft.qmkraft.core.WidgetRuntime
                    .hudVisibility();

                if (event.type() == TouchTracker.EventType.DOWN
                        && !widgetOwned
                        && !blockedByScreen(event.finger())
                        && NativeWidgetRouting.enabled()
                        && hud.mode() ==
                            sulcraft.qmkraft.core.input.HudVisibility.Mode.STREAM_DECK
                        && mc.player != null
                        && mc.gui.screen() == null
                        && mc.isWindowActive()) {

                    var transition = hud.automaticActivity(
                        sulcraft.qmkraft.core.input.AutomaticHudMode
                            .Activity.WORLD_TOUCH
                    );

                    if (transition.changed()) {
                        HudModeTransitions.update();
                        CameraBoundary.advance();

                        // Discard the remainder of this event batch.
                        // Existing contacts remain quarantined until lift.
                        break;
                    }
                }
            }

            NativeWidgetRouting.update();

            GESTURES.cancel();

            if (live)
                release(true);

            return;
        }

        var window = mc.getWindow();

        float aspect =
            (float) window.getGuiScaledWidth()
            / Math.max(1, window.getGuiScaledHeight());

        for (var event : events) {
            boolean widgetOwned =
                NativeWidgetRouting.route(event);

            HudModeTransitions.update();

            if (mc.gui.screen() != null
                    || !sulcraft.qmkraft.core.WidgetRuntime
                        .hudVisibility().gameplayEnabled()) {
                GESTURES.cancel();
                break;
            }

            if (widgetOwned || !live)
                continue;

            GESTURES.accept(
                event,
                aspect,
                finger -> blockedByScreen(finger)
                    || TouchOwnership.reserved(finger)
            );
        }

        NativeWidgetRouting.update();

        if (live) {
            GESTURES.advance(
                System.nanoTime(),
                aspect
            );
        }

        if (!live || heldAction == null)
            return;

        boolean permitted = true;

        if (mining && MiningGesture.suspended()) {
            permitted = false;
        }

        if ("key.use".equals(heldAction)
                && foodHand != null) {

            var player = mc.player;

            boolean ongoing =
                player.isUsingItem()
                && player.getUsedItemHand() == foodHand
                && player.getUseItem()
                    .get(DataComponents.FOOD) != null;

            if (!ongoing) {
                permitted = FoodEligibility.canUseFoodGesture(
                    player,
                    player.getItemInHand(foodHand)
                );
            }
        }

        NativeWorldActions.setDown(
            heldAction,
            permitted
        );
    }
}
