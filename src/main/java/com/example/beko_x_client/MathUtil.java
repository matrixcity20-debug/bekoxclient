package com.example.beko_x_client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class MathUtil {
    private MathUtil() {}

    public static int chunkRadiusFromBlocks(int blocks) {
        return (blocks + 15) / 16;
    }

    public static Vec3d getInterpolatedPos(Entity entity, float tickDelta) {
        double x = entity.prevX + (entity.getX() - entity.prevX) * tickDelta;
        double y = entity.prevY + (entity.getY() - entity.prevY) * tickDelta;
        double z = entity.prevZ + (entity.getZ() - entity.prevZ) * tickDelta;
        return new Vec3d(x, y, z);
    }

    public static boolean isInFrustum(MinecraftClient client, double x, double y, double z) {
        Camera camera = client.gameRenderer.getCamera();
        if (camera == null) return true;

        Vec3d cameraPos = camera.getPos();

        // 1.21.4: getBasicProjectionMatrix takes fov (float), not tickDelta
        float fov = (float)(double) client.options.getFov().getValue();
        Matrix4f projectionMatrix = client.gameRenderer.getBasicProjectionMatrix(fov);

        // 1.21.4: camera.getViewMatrix() removed — reconstruct from camera pitch/yaw
        Matrix4f viewMatrix = new Matrix4f()
                .rotateX((float) Math.toRadians(camera.getPitch()))
                .rotateY((float) Math.toRadians(camera.getYaw() + 180.0f));

        org.joml.Vector4f clip = new org.joml.Vector4f(
                (float) (x - cameraPos.x),
                (float) (y - cameraPos.y),
                (float) (z - cameraPos.z),
                1.0f);
        clip.mul(viewMatrix).mul(projectionMatrix);

        if (clip.w <= 0.0f) return false;

        float ndcX = clip.x / clip.w;
        float ndcY = clip.y / clip.w;
        float ndcZ = clip.z / clip.w;

        return ndcX >= -1.0f && ndcX <= 1.0f
            && ndcY >= -1.0f && ndcY <= 1.0f
            && ndcZ >= -1.0f && ndcZ <= 1.0f;
    }

    public static boolean isEntityInFrustum(MinecraftClient client, Entity entity) {
        // 1.21.4: client.getTickDelta() removed — use render tick counter
        float tickDelta = client.getRenderTickCounter().getTickDelta(true);
        Vec3d pos = getInterpolatedPos(entity, tickDelta);
        return isInFrustum(client, pos.x, pos.y, pos.z);
    }
}
