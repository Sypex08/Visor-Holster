package dev.sypex08.visorholster.fabric;

import dev.sypex08.visorholster.core.client.HolsterAddonClient;
import dev.sypex08.visorholster.core.client.gui.HolsterSettingsScreen;
import dev.sypex08.visorholster.core.client.render.HolsterVRGameEffect;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.compatibility.mcversion.McVersionClientUtils;
import org.vmstudio.visor.core.client.gui.screens.settings.VRSettingsAddonsScreen;
import org.vmstudio.visor.core.client.gui.screens.settings.VRSettingsScreen;

public class VisorHolsterAddonClient extends HolsterAddonClient {

    private boolean wasPauseScreen;

    @Override
    public void onAddonLoad() {
        super.onAddonLoad();

        VisorAPI.addonManager()
                .getRegistries()
                .gameEffects()
                .registerComponent(new HolsterVRGameEffect(this));

    }

    @Override
    public @Nullable String getAddonPackagePath() {
        return null;
    }
}
