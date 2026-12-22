package dev.sypex08.visorholster.core.client.input.action;

import me.phoenixra.atumvr.api.input.profile.VRInteractionProfileType;
import me.phoenixra.atumvr.api.input.profile.types.*;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.input.action.ActionBinding;
import org.vmstudio.visor.api.client.input.action.VRActionSet;
import org.vmstudio.visor.api.client.input.action.framework.VRActionKey;
import org.vmstudio.visor.api.common.HandType;

import java.util.Map;

public class HolsterInteractAction extends VRActionKey {
    public static final String ID_MAIN = "main_holster_interact";
    public static final String ID_OFFHAND = "offhand_holster_interact";

    private final HandType handType;


    public HolsterInteractAction(@NotNull String id, @NotNull VRActionSet actionSet, char character, @NotNull String nameKey, @NotNull HandType handType) {
        super(id, actionSet, character, nameKey);
        this.handType = handType;
    }

    public static void init(){

        VRActionSet gameActionSet = VisorAPI.addonManager().getRegistries().actionSets().getComponent("game");
        gameActionSet.addKeyAction(new HolsterInteractAction(ID_MAIN,gameActionSet, '-',"HolsterInteract(Main)", HandType.MAIN));
        gameActionSet.addKeyAction(new HolsterInteractAction(ID_OFFHAND,gameActionSet, '+',"HolsterInteract(Offhand)", HandType.OFFHAND));
    }


    @Override
    protected void onPress() {
    }

    @Override
    protected void onRelease() {
    }

    @Override
    public @NotNull Map<VRInteractionProfileType, ActionBinding> getDefaultBindings() {
        if (getId().equals(ID_MAIN)) {
            return Map.of(
                    VRInteractionProfileType.VALVE_INDEX,
                    new ActionBinding(
                            ValveIndexProfile.BUTTON_B_RIGHT,
                            ValveIndexProfile.BUTTON_B_LEFT
                    ),
                    VRInteractionProfileType.OCULUS_TOUCH,
                    new ActionBinding(
                            OculusTouchProfile.BUTTON_A,
                            OculusTouchProfile.BUTTON_X
                    ),
                    VRInteractionProfileType.VIVE,
                    new ActionBinding(
                            ViveProfile.BUTTON_GRIP_RIGHT,
                            ViveProfile.BUTTON_GRIP_LEFT
                    ),
                    VRInteractionProfileType.VIVE_COSMOS,
                    new ActionBinding(
                            ViveCosmosProfile.BUTTON_A,
                            ViveCosmosProfile.BUTTON_X
                    ),
                    VRInteractionProfileType.HP_MIXED_REALITY,
                    new ActionBinding(
                            HpMixedRealityProfile.BUTTON_A,
                            HpMixedRealityProfile.BUTTON_X
                    ),
                    VRInteractionProfileType.WINDOWS_MOTION,
                    new ActionBinding(
                            WindowsMotionProfile.BUTTON_GRIP_RIGHT,
                            WindowsMotionProfile.BUTTON_GRIP_LEFT
                    ),
                    VRInteractionProfileType.STEAM_FRAME,
                    new ActionBinding(
                            SteamFrameProfile.BUTTON_A,
                            SteamFrameProfile.BUTTON_DPAD_DOWN
                    )
            );
        } else {
            return Map.of(
                    VRInteractionProfileType.VALVE_INDEX,
                    new ActionBinding(
                            ValveIndexProfile.BUTTON_B_LEFT,
                            ValveIndexProfile.BUTTON_B_RIGHT
                    ),
                    VRInteractionProfileType.OCULUS_TOUCH,
                    new ActionBinding(
                            OculusTouchProfile.BUTTON_X,
                            OculusTouchProfile.BUTTON_A
                    ),
                    VRInteractionProfileType.VIVE,
                    new ActionBinding(
                            ViveProfile.BUTTON_GRIP_LEFT,
                            ViveProfile.BUTTON_GRIP_RIGHT
                    ),
                    VRInteractionProfileType.VIVE_COSMOS,
                    new ActionBinding(
                            ViveCosmosProfile.BUTTON_X,
                            ViveCosmosProfile.BUTTON_A
                    ),
                    VRInteractionProfileType.HP_MIXED_REALITY,
                    new ActionBinding(
                            HpMixedRealityProfile.BUTTON_X,
                            HpMixedRealityProfile.BUTTON_A
                    ),
                    VRInteractionProfileType.WINDOWS_MOTION,
                    new ActionBinding(
                            WindowsMotionProfile.BUTTON_GRIP_LEFT,
                            WindowsMotionProfile.BUTTON_GRIP_RIGHT
                    ),
                    VRInteractionProfileType.STEAM_FRAME,
                    new ActionBinding(
                            SteamFrameProfile.BUTTON_DPAD_DOWN,
                            SteamFrameProfile.BUTTON_A
                    )
            );
        }
    }

}
