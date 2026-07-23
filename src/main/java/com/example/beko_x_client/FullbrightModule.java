package com.example.beko_x_client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

public class FullbrightModule extends Module {

    public FullbrightModule() {
        super("Fullbright", "Karanlık alanları tam aydınlık yapar", "key.bekoxclient.toggle_fullbright");
    }

    @Override
    public void onEnable() {
        sendMessage("Fullbright enabled");
    }

    @Override
    public void onDisable() {
        sendMessage("Fullbright disabled");
        // Disable edilince Minecraft'ın kendi lightmap'ini yenilesin.
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.gameRenderer != null) {
            client.execute(() -> client.gameRenderer.getLightmapTextureManager().update(0f));
        }
    }

    @Override public void onTick(MinecraftClient client) {}

    @Override
    public void onRender(EspRenderer renderer, MatrixStack matrices,
                         VertexConsumerProvider vertexConsumers, float tickDelta) {}
}
