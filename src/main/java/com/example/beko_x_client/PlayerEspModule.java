package com.example.beko_x_client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import java.util.List;

public class PlayerEspModule extends EspModule {
    public PlayerEspModule() {
        super("Player ESP", "Shows player names and health bars", "key.bekoxclient.toggle_player_esp");
    }

    @Override
    public void onRender(com.example.beko_x_client.EspRenderer renderer, MatrixStack matrices, VertexConsumerProvider vertexConsumers, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        TextRenderer2D textRenderer = renderer.getTextRenderer();
        List<PlayerEntity> players = EntityUtil.getVisiblePlayers(client.world, client.player, config.maxRenderDistance);
        
        for (PlayerEntity player : players) {
            if (player == client.player) continue;
            if (config.enableFrustumCulling && !MathUtil.isEntityInFrustum(client, player)) continue;

            Vec3d pos = MathUtil.getInterpolatedPos(player, tickDelta);
            double distance = client.player.distanceTo(player);
            
            String name = player.getName().getString();
            float health = player.getHealth();
            float maxHealth = player.getMaxHealth();
            float healthPercent = health / maxHealth;
            
            int nameColor = config.playerNameColor;
            int healthColor = interpolateHealthColor(healthPercent);
            
            textRenderer.queueEntityText(pos, name, distance, nameColor, health, maxHealth, healthColor, config);
        }
    }

    private int interpolateHealthColor(float percent) {
        int red = (int) (255 * (1 - percent));
        int green = (int) (255 * percent);
        return 0xFF000000 | (red << 16) | (green << 8);
    }
}