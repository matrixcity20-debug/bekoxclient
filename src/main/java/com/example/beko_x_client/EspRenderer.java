package com.example.beko_x_client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

public class EspRenderer {
    private final BoxRenderer boxRenderer = new BoxRenderer();
    private final TextRenderer2D textRenderer = new TextRenderer2D();

    public BoxRenderer getBoxRenderer() {
        return boxRenderer;
    }

    public TextRenderer2D getTextRenderer() {
        return textRenderer;
    }

    public void beginFrame(MatrixStack matrices, VertexConsumerProvider vertexConsumers, float lineWidth) {
        boxRenderer.beginFrame(matrices, vertexConsumers, lineWidth);
    }

    public void endFrame() {
        boxRenderer.endFrame();
    }
}