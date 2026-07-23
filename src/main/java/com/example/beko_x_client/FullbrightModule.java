package com.example.beko_x_client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

public class FullbrightModule extends Module {

    public FullbrightModule() {
        super("Fullbright", "Karanlık alanları tam aydınlık yapar", "key.bekoxclient.toggle_fullbright");
    }

    @Override
    public void onEnable() {
        sendMessage("Fullbright enabled");
        markDirty();
    }

    @Override
    public void onDisable() {
        sendMessage("Fullbright disabled");
        markDirty();
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (isEnabled()) markDirty();
    }

    private void markDirty() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.gameRenderer != null) {
            LightmapTextureManager lm = client.gameRenderer.getLightmapTextureManager();
            if (lm != null) client.execute(() -> lm.update(0f));
        }
    }

    @Override
    public void onRender(EspRenderer renderer, MatrixStack matrices,
                         VertexConsumerProvider vertexConsumers, float tickDelta) {}
}
