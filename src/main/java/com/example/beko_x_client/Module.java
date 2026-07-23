package com.example.beko_x_client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public abstract class Module {
    protected final String name;
    protected final String description;
    protected final String keybindTranslationKey;
    // volatile: chunk building happens on worker threads; main thread sets this,
    // worker threads must see the updated value immediately.
    protected volatile boolean enabled = false;
    protected int keybindCode = -1;

    public Module(String name, String description, String keybindTranslationKey) {
        this.name = name;
        this.description = description;
        this.keybindTranslationKey = keybindTranslationKey;
    }

    public abstract void onEnable();
    public abstract void onDisable();
    public abstract void onTick(MinecraftClient client);
    public abstract void onRender(com.example.beko_x_client.EspRenderer renderer, net.minecraft.client.util.math.MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider vertexConsumers, float tickDelta);

    public void toggle() {
        enabled = !enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            if (enabled) onEnable(); else onDisable();
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getKeybindTranslationKey() {
        return keybindTranslationKey;
    }

    public int getKeybindCode() {
        return keybindCode;
    }

    public void setKeybindCode(int keybindCode) {
        this.keybindCode = keybindCode;
    }

    protected void sendMessage(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("§b[BekoX] §r" + message), false);
        }
    }
}