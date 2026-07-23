package com.example.beko_x_client;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

public class RenderEventHandler {
    private final EspRenderer espRenderer;
    private final ModuleManager moduleManager;

    public RenderEventHandler(EspRenderer espRenderer, ModuleManager moduleManager) {
        this.espRenderer = espRenderer;
        this.moduleManager = moduleManager;
    }

    public void onWorldRender(WorldRenderContext context) {
        if (espRenderer == null || moduleManager == null) return;

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider vertexConsumers = context.consumers();
        float tickDelta = context.tickCounter().getTickDelta(true);

        if (matrices == null || vertexConsumers == null) return;

        matrices.push();
        float lineWidth = BekoXClient.getInstance().getConfig().espLineWidth;
        espRenderer.beginFrame(matrices, vertexConsumers, lineWidth);
        try {
            moduleManager.onRender(espRenderer, matrices, vertexConsumers, tickDelta);

            // ── ESP THROUGH-BLOCKS NOTU ────────────────────────────────────────
            // CustomRenderLayer.getEspLines() zaten ALWAYS_DEPTH_TEST kullanıyor.
            // Bu, Minecraft kendi buffer'ını flush ettiğinde glDepthFunc'ı
            // GL_ALWAYS'e ayarlar — dolayısıyla ESP kutuları duvarların ardında
            // görünür. immediate.draw() çağrısına GEREK YOK; aksine tüm
            // Minecraft render buffer'larını mid-frame flush ettiği için
            // state corruption ve crash'e yol açıyordu. Kaldırıldı.
        } finally {
            espRenderer.endFrame();
            matrices.pop();
        }
    }
}
