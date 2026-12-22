package dev.sypex08.visorholster.core.client.input;

import dev.sypex08.visorholster.core.client.input.action.HolsterInteractAction;
import dev.sypex08.visorholster.core.client.settings.HolsterClientSettings;
import dev.sypex08.visorholster.core.common.network.HolsterChannel;
import dev.sypex08.visorholster.core.common.network.HolsterInteractionPayload;
import net.minecraft.client.Minecraft;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.events.input.ActionButtonVREvent;
import org.vmstudio.visor.api.client.input.action.ActionBinding;
import org.vmstudio.visor.api.client.input.action.VRAction;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.eventbus.listener.VREventHandler;
import org.vmstudio.visor.api.common.eventbus.listener.VREventListener;
import org.vmstudio.visor.api.compatibility.mcversion.McVersionClientUtils;

import java.util.EnumMap;
import java.util.Objects;

public final class HolsterInputListener implements VREventListener {

    private static final EnumMap<HandType, Integer> touchingSlots =
            new EnumMap<>(HandType.class);

    public static void setTouchingSlot(HandType hand, int slot) {
        touchingSlots.put(hand, slot);
    }

    public static void clearTouchingSlots() {
        touchingSlots.clear();
    }

    @VREventHandler
    public void onActionButton(ActionButtonVREvent event) {

        if (!event.isPressEvent()) {
            return;
        }

        if (McVersionClientUtils.screen() != null) {
            return;
        }

        String actionId = event.getActionButton().getId();

        HandType rightMouseHand = getRightMouseHand(actionId);

        Minecraft minecraft = Minecraft.getInstance();

        if (!HolsterClientSettings.isEnabled()
                || !HolsterClientSettings.isButtonInteractMode()
                || minecraft.player == null
                || minecraft.level == null
                || minecraft.isPaused()) {
            return;
        }

        if (HolsterClientSettings.isEditMode()) {
            if (rightMouseHand != null) {
                event.setCanceled(true);
            }
            return;
        }


        HandType hand = rightMouseHand != null
                ? rightMouseHand
                : getHolsterHand(actionId);

        if (hand == null) {
            return;
        }

        int slot = touchingSlots.getOrDefault(hand, -1);

        if (slot < 0 || slot >= HolsterClientSettings.getHolsterCount()) {
            return;
        }

        boolean sharedBinding = sharesRightMouseBinding(hand);

        if (rightMouseHand != null) {
            if (!sharedBinding) {
                return;
            }

            event.setCanceled(true);
        } else if (sharedBinding) {
            return;
        }

        HolsterChannel.get().sendToServer(
                new HolsterInteractionPayload(
                        hand == HandType.MAIN,
                        slot
                )
        );
    }

    private static HandType getRightMouseHand(String id) {
        if ("mouse_right_main".equals(id)) {
            return HandType.MAIN;
        }

        if ("mouse_right_offhand".equals(id)) {
            return HandType.OFFHAND;
        }

        return null;
    }

    private static HandType getHolsterHand(String id) {
        if (HolsterInteractAction.ID_MAIN.equals(id)) {
            return HandType.MAIN;
        }

        if (HolsterInteractAction.ID_OFFHAND.equals(id)) {
            return HandType.OFFHAND;
        }

        return null;
    }

    private static boolean sharesRightMouseBinding(HandType hand) {
        var inputManager = VisorAPI.client().getInputManager();
        var profile = inputManager.getActiveProfile();
        var actionSet = inputManager.getActiveSet();

        if (profile == null || actionSet == null) {
            return false;
        }

        String holsterId = hand == HandType.MAIN
                ? HolsterInteractAction.ID_MAIN
                : HolsterInteractAction.ID_OFFHAND;

        VRAction holsterAction = actionSet.getAction(holsterId);
        VRAction rightMouseAction = inputManager.getActionRightMouse(hand);

        if (holsterAction == null || rightMouseAction == null) {
            return false;
        }

        var holsterBinding = holsterAction.getBinding(profile);
        var mouseBinding = rightMouseAction.getBinding(profile);

        if (holsterBinding == null || mouseBinding == null) {
            return false;
        }

        boolean leftHanded = inputManager.isLeftHanded();
        var holsterButton = holsterBinding.getActionId(leftHanded);
        var mouseButton = mouseBinding.getActionId(leftHanded);

        if (holsterButton == null
                || Objects.equals(holsterButton, ActionBinding.ID_EMPTY)) {
            return false;
        }

        return Objects.equals(holsterButton, mouseButton)
                && Objects.equals(
                holsterBinding.getActionKeyModifier(leftHanded),
                mouseBinding.getActionKeyModifier(leftHanded)
        );
    }
}