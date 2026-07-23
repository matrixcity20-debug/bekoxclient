package com.example.beko_x_client;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public final class EntityUtil {
    private EntityUtil() {}

    /**
     * Returns all enemy players within {@code maxDistance} blocks.
     *
     * FIX: removed {@code canSee()} — that call does a raycasting operation
     * every render frame per player, which is expensive. More importantly,
     * an ESP should show players even through walls (that's its purpose).
     */
    public static List<PlayerEntity> getVisiblePlayers(World world,
                                                       PlayerEntity localPlayer,
                                                       int maxDistance) {
        List<PlayerEntity> result = new ArrayList<>();
        double maxDistSq = (double) maxDistance * maxDistance;

        for (PlayerEntity player : world.getPlayers()) {
            if (player == localPlayer) continue;
            if (player.isSpectator()) continue;
            if (player.squaredDistanceTo(localPlayer) > maxDistSq) continue;
            result.add(player);
        }
        return result;
    }
}
