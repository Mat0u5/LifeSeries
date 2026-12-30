package net.mat0u5.lifeseries.client.events;

import com.mojang.blaze3d.platform.InputConstants;
import net.mat0u5.lifeseries.client.features.abilities.AbilitiesClient;
import net.mat0u5.lifeseries.client.network.LifeSeriesNetworkHandlerClient;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.lifeseries.utils.versions.VersionControl;
import net.mat0u5.matlib.client.events.ClientRegistryEvents;
import net.minecraft.client.KeyMapping;

import java.util.List;

public class ClientKeybinds {
    public static KeyMapping superpower;
    public static KeyMapping openConfig;
    public static KeyMapping runCommand;
    public static KeyMapping openAbilityScreen;
    public static final KeyMapping[] triggerAbility = new KeyMapping[Ability.TRIGGER_KEYBIND_SLOTS];
    private static final int[] TRIGGER_ABILITY_KEYS = {InputConstants.KEY_C, InputConstants.KEY_X, InputConstants.KEY_Z, InputConstants.KEY_U, InputConstants.KEY_I};

    //? if <= 1.21.6 {
    /*public static final String KEYBIND_ID = "key.category.lifeseries.general";
     *///?} else {
    public static KeyMapping.Category KEYBIND_ID = KeyMapping.Category.register(IdentifierHelper.lifeseries("general"));
    //?}

    public static void tick() {
        while (superpower != null && superpower.consumeClick()) {
            LifeSeriesNetworkHandlerClient.pressSuperpowerKey();
        }
        while (runCommand != null && runCommand.consumeClick() && VersionControl.isDevVersion()) {
            LifeSeriesNetworkHandlerClient.pressRunCommandKey();
        }
        while (openConfig != null && openConfig.consumeClick()) {
            LifeSeriesNetworkHandlerClient.pressOpenConfigKey();
        }
        while (openAbilityScreen != null && openAbilityScreen.consumeClick()) {
            AbilitiesClient.onPressOpenScreenKey();
        }
        for (int slot = 0; slot < triggerAbility.length; slot++) {
            while (triggerAbility[slot] != null && triggerAbility[slot].consumeClick()) {
                AbilitiesClient.onPressTriggerAbility(slot);
            }
        }
    }

    public static void register() {
        //? if <= 26.2 {
        /*var type = InputConstants.Type.KEYSYM;
        *///?} else {
        var type = InputConstants.Type.KEYBOARD;
        //?}

        superpower = new KeyMapping(
                "key.lifeseries.superpower",
                type,
                //? if <= 1.21.5 {
                /*InputConstants.KEY_G,
                 *///?} else {
                InputConstants.KEY_R,
                //?}
                KEYBIND_ID
        );
        openConfig = new KeyMapping(
                "key.lifeseries.openconfig",
                type,
                InputConstants.UNKNOWN.getValue(),
                KEYBIND_ID
        );
        openAbilityScreen = new KeyMapping(
                "key.lifeseries.openabilities",
                type,
                InputConstants.KEY_J,
                KEYBIND_ID
        );
        for (int slot = 0; slot < triggerAbility.length; slot++) {
            triggerAbility[slot] = new KeyMapping(
                    slot == 0 ? "key.lifeseries.triggerability" : "key.lifeseries.triggerability." + (slot + 1),
                    type,
                    TRIGGER_ABILITY_KEYS[slot],
                    KEYBIND_ID
            );
        }
        if (VersionControl.isDevVersion()) {
            runCommand = new KeyMapping(
                    "key.lifeseries.runcommand",
                    type,
                    InputConstants.KEY_RALT,
                    KEYBIND_ID
            );
        }
        ClientRegistryEvents.KEYBIND.register(list -> {
            if (!list.contains(superpower)) {
                list.add(superpower);
                list.add(openConfig);
                list.add(openAbilityScreen);
                list.addAll(List.of(triggerAbility));
                if (VersionControl.isDevVersion()) {
                    list.add(runCommand);
                }
            }
        });
    }
}