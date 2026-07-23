package com.example.beko_x_client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class TextRenderer2D {
    private final MinecraftClient client = MinecraftClient.getInstance();

    /** Lazy accessor — client.textRenderer is null until fonts finish loading. */
    private TextRenderer tr() { return client.textRenderer; }

    // Queued draw entries — populated during AFTER_ENTITIES, flushed during HUD render.
    private final List<PendingEntry> pendingEntries = new ArrayList<>();

    // Queued block label entries (ore/chest names).
    private final List<PendingBlockEntry> pendingBlockEntries = new ArrayList<>();

    private static final class PendingBlockEntry {
        final int screenX, screenY;
        final String name;
        final int color;

        PendingBlockEntry(int screenX, int screenY, String name, int color) {
            this.screenX = screenX;
            this.screenY = screenY;
            this.name = name;
            this.color = color;
        }
    }

    private static final class PendingEntry {
        final int screenX, screenY;
        final String name;
        final double distance;
        final int nameColor;
        final float health, maxHealth;
        final int healthColor;
        final ClientConfig config;

        PendingEntry(int screenX, int screenY, String name, double distance,
                     int nameColor, float health, float maxHealth, int healthColor,
                     ClientConfig config) {
            this.screenX = screenX;
            this.screenY = screenY;
            this.name = name;
            this.distance = distance;
            this.nameColor = nameColor;
            this.health = health;
            this.maxHealth = maxHealth;
            this.healthColor = healthColor;
            this.config = config;
        }
    }

    /**
     * Called during AFTER_ENTITIES world render.
     * Projects a block position to screen space and queues a simple name label for the HUD pass.
     * The label is drawn centered just above the block.
     */
    public void queueBlockLabel(Vec3d blockPos, String name, int color) {
        if (client.gameRenderer == null || client.getWindow() == null) return;

        Vec3d cameraPos = client.gameRenderer.getCamera().getPos();
        Vec3d relativePos = blockPos.subtract(cameraPos);

        double[] screenCoords = projectToScreen(relativePos);
        if (screenCoords == null) return;

        pendingBlockEntries.add(new PendingBlockEntry(
                (int) screenCoords[0], (int) screenCoords[1], name, color));
    }

    /**
     * Called during AFTER_ENTITIES world render.
     * Projects entity position to screen space and queues a draw call for the HUD pass.
     */
    public void queueEntityText(Vec3d entityPos, String name, double distance,
                                int nameColor, float health, float maxHealth, int healthColor,
                                ClientConfig config) {
        if (client.gameRenderer == null || client.getWindow() == null) return;

        Vec3d cameraPos = client.gameRenderer.getCamera().getPos();
        Vec3d relativePos = entityPos.subtract(cameraPos);

        double[] screenCoords = projectToScreen(relativePos);
        if (screenCoords == null) return;

        pendingEntries.add(new PendingEntry(
                (int) screenCoords[0], (int) screenCoords[1],
                name, distance, nameColor, health, maxHealth, healthColor, config));
    }

    /**
     * Called during HudRenderCallback — draws all queued entries using the real DrawContext
     * provided by the HUD render pass, then clears the queue.
     */
    public void flush(DrawContext drawContext) {
        for (PendingEntry e : pendingEntries) {
            MatrixStack matrices = drawContext.getMatrices();

            float scale = e.config.fontScale;
            matrices.push();
            matrices.translate(e.screenX, e.screenY, 0);
            matrices.scale(scale, scale, 1.0f);

            int nameWidth = tr().getWidth(e.name);
            drawContext.drawTextWithShadow(tr(), e.name, -nameWidth / 2, -12, e.nameColor);

            if (e.config.showDistance) {
                String distText = String.format("%.1fm", e.distance);
                int distWidth = tr().getWidth(distText);
                drawContext.drawTextWithShadow(tr(), distText, -distWidth / 2, 2, 0xFFAAAAAA);
            }

            if (e.config.showHealthBar) {
                drawHealthBar(drawContext, e.health, e.maxHealth, e.healthColor, nameWidth);
            }

            matrices.pop();
        }
        pendingEntries.clear();

        // Draw block labels (ore / chest names).
        for (PendingBlockEntry e : pendingBlockEntries) {
            MatrixStack matrices = drawContext.getMatrices();
            matrices.push();
            matrices.translate(e.screenX, e.screenY, 0);
            matrices.scale(0.85f, 0.85f, 1.0f);
            int nameWidth = tr().getWidth(e.name);
            // Outline for readability (draw shifted copies in black first).
            drawContext.drawTextWithShadow(tr(), e.name, -nameWidth / 2, -5, e.color);
            matrices.pop();
        }
        pendingBlockEntries.clear();
    }

    private void drawHealthBar(DrawContext drawContext,
                               float health, float maxHealth, int color, int textWidth) {
        int barWidth  = Math.max(textWidth, 60);
        int barHeight = 4;
        int bx = -barWidth / 2;
        int by = 12;

        float percent = health / maxHealth;
        int filledWidth = (int) (barWidth * percent);

        drawContext.fill(bx, by, bx + barWidth,   by + barHeight, 0x80000000);
        drawContext.fill(bx, by, bx + filledWidth, by + barHeight, color);
        drawContext.drawBorder(bx, by, barWidth, barHeight, 0xFF000000);
    }

    private double[] projectToScreen(Vec3d worldPos) {
        Camera camera = client.gameRenderer.getCamera();
        if (camera == null) return null;

        // 1.21.4: getBasicProjectionMatrix takes fov (float), not tickDelta
        float fov = (float)(double) client.options.getFov().getValue();
        Matrix4f projectionMatrix = client.gameRenderer.getBasicProjectionMatrix(fov);

        // 1.21.4: camera.getViewMatrix() removed — reconstruct from camera pitch/yaw.
        // View matrix = inverse of camera-to-world rotation = Rx(-pitch) * Ry(-(yaw+180)).
        // JOML: new Matrix4f().rotateX(a).rotateY(b) → applies Ry first, then Rx.
        // So: Rx(-pitch) * Ry(-(yaw+180)) = rotateX(-pitch).rotateY(-(yaw+180)).
        // Eski kod her iki açıyı da +işaretiyle kullandığı için etiketler ekranın
        // tersine yansıyordu (çoğu zaman off-screen kalıyordu).
        Matrix4f viewMatrix = new Matrix4f()
                .rotateX((float) Math.toRadians(-camera.getPitch()))
                .rotateY((float) Math.toRadians(-(camera.getYaw() + 180.0f)));

        org.joml.Vector4f clip = new org.joml.Vector4f(
                (float) worldPos.x, (float) worldPos.y, (float) worldPos.z, 1.0f);
        clip.mul(viewMatrix).mul(projectionMatrix);

        if (clip.w <= 0.0f) return null;

        float ndcX = clip.x / clip.w;
        float ndcY = clip.y / clip.w;

        if (ndcX < -1.0f || ndcX > 1.0f || ndcY < -1.0f || ndcY > 1.0f) return null;

        int width  = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();

        double screenX = (ndcX *  0.5 + 0.5) * width;
        double screenY = (ndcY * -0.5 + 0.5) * height;

        return new double[]{screenX, screenY};
    }
}
