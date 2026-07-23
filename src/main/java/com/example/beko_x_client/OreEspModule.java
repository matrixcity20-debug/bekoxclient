package com.example.beko_x_client;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.Chunk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class OreEspModule extends EspModule {

    private static final Set<Block> ORE_BLOCKS = Set.of(
        Blocks.COAL_ORE,          Blocks.DEEPSLATE_COAL_ORE,
        Blocks.COPPER_ORE,        Blocks.DEEPSLATE_COPPER_ORE,
        Blocks.IRON_ORE,          Blocks.DEEPSLATE_IRON_ORE,   Blocks.RAW_IRON_BLOCK,
        Blocks.GOLD_ORE,          Blocks.DEEPSLATE_GOLD_ORE,   Blocks.RAW_GOLD_BLOCK,
        Blocks.REDSTONE_ORE,      Blocks.DEEPSLATE_REDSTONE_ORE, Blocks.REDSTONE_BLOCK,
        Blocks.LAPIS_ORE,         Blocks.DEEPSLATE_LAPIS_ORE,  Blocks.LAPIS_BLOCK,
        Blocks.DIAMOND_ORE,       Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.DIAMOND_BLOCK,
        Blocks.EMERALD_ORE,       Blocks.DEEPSLATE_EMERALD_ORE, Blocks.EMERALD_BLOCK,
        Blocks.NETHER_GOLD_ORE,
        Blocks.NETHER_QUARTZ_ORE, Blocks.QUARTZ_BLOCK,
        Blocks.ANCIENT_DEBRIS,    Blocks.NETHERITE_BLOCK
    );

    // ── Position cache ─────────────────────────────────────────────────────────
    // FIX: scanning ALL chunks EVERY render frame caused millions of block
    // checks per second, destroying FPS and creating massive GC pressure.
    // Solution: cache results from onTick(); onRender() only iterates the cache.
    private volatile List<BlockPos> cachedPositions = Collections.emptyList();
    private int lastPlayerChunkX = Integer.MIN_VALUE;
    private int lastPlayerChunkZ = Integer.MIN_VALUE;
    private int rescanCooldown   = 0;
    /** Re-scan every 40 ticks (~2 s) even if the player hasn't changed chunk. */
    private static final int RESCAN_INTERVAL = 40;

    public OreEspModule() {
        super("Ore ESP", "Highlights ores with colored boxes", "key.bekoxclient.toggle_ore_esp");
    }

    // ── Tick: heavy scanning happens here, not in render ──────────────────────

    @Override
    public void onTick(MinecraftClient client) {
        if (client.world == null || client.player == null) return;

        int chunkX = client.player.getBlockX() >> 4;
        int chunkZ = client.player.getBlockZ() >> 4;

        boolean movedChunk = (chunkX != lastPlayerChunkX || chunkZ != lastPlayerChunkZ);

        if (movedChunk || rescanCooldown <= 0) {
            rescanPositions(client, chunkX, chunkZ);
            lastPlayerChunkX = chunkX;
            lastPlayerChunkZ = chunkZ;
            rescanCooldown   = RESCAN_INTERVAL;
        } else {
            rescanCooldown--;
        }
    }

    /** Scans surrounding chunks and stores all ore positions in the cache. */
    private void rescanPositions(MinecraftClient client, int playerChunkX, int playerChunkZ) {
        int chunkRadius = MathUtil.chunkRadiusFromBlocks(config.maxRenderDistance);
        List<BlockPos> newList = new ArrayList<>();

        for (int cx = -chunkRadius; cx <= chunkRadius; cx++) {
            for (int cz = -chunkRadius; cz <= chunkRadius; cz++) {
                Chunk chunk = client.world.getChunk(playerChunkX + cx, playerChunkZ + cz);
                if (chunk == null) continue;
                newList.addAll(BlockUtil.findOresInChunk(chunk, ORE_BLOCKS));
            }
        }

        // Publish atomically so the render thread always sees a complete list.
        cachedPositions = Collections.unmodifiableList(newList);
    }

    // ── Render: read-only, no scanning ────────────────────────────────────────

    @Override
    public void onRender(EspRenderer renderer, MatrixStack matrices,
                         VertexConsumerProvider vertexConsumers, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        BoxRenderer boxRenderer = renderer.getBoxRenderer();
        TextRenderer2D textRenderer = renderer.getTextRenderer();
        // Take a local snapshot to avoid race conditions with onTick updates.
        List<BlockPos> positions = cachedPositions;

        for (BlockPos pos : positions) {
            if (!isInRenderDistance(pos.getX(), pos.getY(), pos.getZ())) continue;

            Block block = client.world.getBlockState(pos).getBlock();
            // Skip if the block was broken since the last scan.
            if (block == Blocks.AIR) continue;

            int color = getOreColor(block);
            Box box = new Box(pos.getX(), pos.getY(), pos.getZ(),
                              pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
            boxRenderer.drawBox(matrices, vertexConsumers, box, color, tickDelta);

            // Queue name label slightly above the block center.
            Vec3d labelPos = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5);
            textRenderer.queueBlockLabel(labelPos, getOreName(block), color);
        }
    }

    /** Returns a display-friendly ore name, e.g. "ancient_debris" → "Ancient Debris". */
    private String getOreName(Block block) {
        String key = BlockUtil.getOreKey(block);
        String[] words = key.split("_");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(word.charAt(0)));
            sb.append(word.substring(1));
        }
        return sb.toString();
    }

    @Override
    public void onEnable() {
        // Force an immediate rescan when the module is turned on.
        lastPlayerChunkX = Integer.MIN_VALUE;
        rescanCooldown   = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        cachedPositions = Collections.emptyList();
        super.onDisable();
    }

    private int getOreColor(Block block) {
        return config.getOreColor(BlockUtil.getOreKey(block));
    }
}
