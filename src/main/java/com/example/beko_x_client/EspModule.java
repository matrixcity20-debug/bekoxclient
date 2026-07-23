package com.example.beko_x_client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;

public abstract class EspModule extends Module {
    protected final com.example.beko_x_client.ClientConfig config;

    public EspModule(String name, String description, String keybindTranslationKey) {
        super(name, description, keybindTranslationKey);
        this.config = BekoXClient.getInstance().getConfig();
    }

    @Override
    public void onEnable() {
        sendMessage(name + " enabled");
    }

    @Override
    public void onDisable() {
        sendMessage(name + " disabled");
    }

    @Override
    public void onTick(MinecraftClient client) {
    }

    @Override
    public void onRender(com.example.beko_x_client.EspRenderer renderer, MatrixStack matrices, VertexConsumerProvider vertexConsumers, float tickDelta) {
    }

    protected boolean isInRenderDistance(double x, double y, double z) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return false;
        double dx = x - client.player.getX();
        double dy = y - client.player.getY();
        double dz = z - client.player.getZ();
        return (dx * dx + dy * dy + dz * dz) <= (config.maxRenderDistance * config.maxRenderDistance);
    }
}