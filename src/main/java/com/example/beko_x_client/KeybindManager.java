package com.example.beko_x_client;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class KeybindManager {
    private final List<KeyBinding> keyBindings = new ArrayList<>();
    private final List<Module> registeredModules = new ArrayList<>();

    public void registerKeybindings() {
        KeyBinding oreEspKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.bekoxclient.toggle_ore_esp",
            GLFW.GLFW_KEY_O,
            "category.bekoxclient.main"
        ));
        KeyBinding playerEspKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.bekoxclient.toggle_player_esp",
            GLFW.GLFW_KEY_P,
            "category.bekoxclient.main"
        ));
        KeyBinding chestEspKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.bekoxclient.toggle_chest_esp",
            GLFW.GLFW_KEY_C,
            "category.bekoxclient.main"
        ));
        KeyBinding xrayKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.bekoxclient.toggle_xray",
            GLFW.GLFW_KEY_X,
            "category.bekoxclient.main"
        ));
        KeyBinding fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.bekoxclient.toggle_fullbright",
            GLFW.GLFW_KEY_F,
            "category.bekoxclient.main"
        ));
        KeyBinding configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.bekoxclient.open_config",
            GLFW.GLFW_KEY_B,
            "category.bekoxclient.main"
        ));

        keyBindings.add(oreEspKey);
        keyBindings.add(playerEspKey);
        keyBindings.add(chestEspKey);
        keyBindings.add(xrayKey);
        keyBindings.add(fullbrightKey);
        keyBindings.add(configKey);
    }

    public void registerModuleKeybinds(List<Module> modules) {
        registeredModules.addAll(modules);
        for (int i = 0; i < Math.min(modules.size(), keyBindings.size() - 1); i++) {
            // 1.21.4: getDefaultKeyCode() removed — use getDefaultKey().getCode()
            modules.get(i).setKeybindCode(keyBindings.get(i).getDefaultKey().getCode());
        }
    }

    public void handleKeyPresses(net.minecraft.client.MinecraftClient client) {
        for (int i = 0; i < registeredModules.size(); i++) {
            KeyBinding keyBinding = keyBindings.get(i);
            if (keyBinding.wasPressed()) {
                Module module = registeredModules.get(i);
                module.toggle();
                // Null check: world dışındayken (ana menü vs.) player null olabilir.
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("§b[BekoX] §r" + module.getName() + " " + (module.isEnabled() ? "§aenabled" : "§cdisabled")), true);
                }
            }
        }
        
        // Config tuşu — listenin sonuncusu (index 5)
        if (keyBindings.get(5).wasPressed()) {
            openConfigScreen(client);
        }
    }

    private void openConfigScreen(net.minecraft.client.MinecraftClient client) {
        client.setScreen(new com.example.beko_x_client.ConfigScreen(client.currentScreen));
    }
}