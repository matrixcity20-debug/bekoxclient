package com.example.beko_x_client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Draws wireframe ESP boxes using {@link CustomRenderLayer#ESP_LINES}.
 *
 * Eski kodda beginFrame() icinde RenderSystem.disableDepthTest() cagriliyordu,
 * endFrame() icinde ise enableDepthTest(). Sorun: VertexConsumerProvider deferred
 * (ertelenmis) bir buffer; gercek glDrawArrays() frame sonunda cagrilir, o noktada
 * endFrame() coktan depth test'i geri acmis olur. Ayrica RenderLayer.getLines()
 * .startDrawing() glDepthFunc'i GL_LEQUAL'a sifirlar.
 *
 * Duzeltme: CustomRenderLayer.ESP_LINES, ALWAYS_DEPTH_TEST fazini icerir.
 * startDrawing() glDepthFunc'i draw'dan hemen once GL_ALWAYS yapar.
 * Tum GL durumu (depth, blend, cull, shader, line width) layer fazlari tarafindan
 * yonetilir; baska RenderSystem cagrisi gerekmez.
 */
public class BoxRenderer {
    private VertexConsumer vertexConsumer;
    private final MinecraftClient client = MinecraftClient.getInstance();

    public void beginFrame(MatrixStack matrices, VertexConsumerProvider vertexConsumers, float lineWidth) {
        this.vertexConsumer = vertexConsumers.getBuffer(CustomRenderLayer.getEspLines(lineWidth));
    }

    public void endFrame() {
        this.vertexConsumer = null;
    }

    public void drawBox(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                        Box box, int color, float tickDelta) {
        Vec3d cameraPos = client.gameRenderer.getCamera().getPos();
        double x  = box.minX - cameraPos.x;
        double y  = box.minY - cameraPos.y;
        double z  = box.minZ - cameraPos.z;
        double x2 = box.maxX - cameraPos.x;
        double y2 = box.maxY - cameraPos.y;
        double z2 = box.maxZ - cameraPos.z;

        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8)  & 0xFF) / 255.0f;
        float b = (color         & 0xFF) / 255.0f;
        float a = ((color >> 24) & 0xFF) / 255.0f;

        MatrixStack.Entry entry = matrices.peek();

        // Alt yuz
        drawLine(entry, x,  y,  z,  x2, y,  z,  r, g, b, a);
        drawLine(entry, x2, y,  z,  x2, y,  z2, r, g, b, a);
        drawLine(entry, x2, y,  z2, x,  y,  z2, r, g, b, a);
        drawLine(entry, x,  y,  z2, x,  y,  z,  r, g, b, a);
        // Ust yuz
        drawLine(entry, x,  y2, z,  x2, y2, z,  r, g, b, a);
        drawLine(entry, x2, y2, z,  x2, y2, z2, r, g, b, a);
        drawLine(entry, x2, y2, z2, x,  y2, z2, r, g, b, a);
        drawLine(entry, x,  y2, z2, x,  y2, z,  r, g, b, a);
        // Dikey kenarlar
        drawLine(entry, x,  y,  z,  x,  y2, z,  r, g, b, a);
        drawLine(entry, x2, y,  z,  x2, y2, z,  r, g, b, a);
        drawLine(entry, x2, y,  z2, x2, y2, z2, r, g, b, a);
        drawLine(entry, x,  y,  z2, x,  y2, z2, r, g, b, a);
    }

    private void drawLine(MatrixStack.Entry entry,
                          double x1, double y1, double z1,
                          double x2, double y2, double z2,
                          float r, float g, float b, float a) {
        Matrix4f mat = entry.getPositionMatrix();

        float dx = (float)(x2 - x1);
        float dy = (float)(y2 - y1);
        float dz = (float)(z2 - z1);
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len > 1e-6f) { dx /= len; dy /= len; dz /= len; }

        vertexConsumer
                .vertex(mat, (float) x1, (float) y1, (float) z1)
                .color(r, g, b, a)
                .normal(dx, dy, dz);

        vertexConsumer
                .vertex(mat, (float) x2, (float) y2, (float) z2)
                .color(r, g, b, a)
                .normal(dx, dy, dz);
    }
}
