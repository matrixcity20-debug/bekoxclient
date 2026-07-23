package com.example.beko_x_client;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.chunk.Chunk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class ChestEspModule extends EspModule {

    private static final Set<Block> CHEST_BLOCKS = Set.of(
        Blocks.CHEST,
        Blocks.TRAPPED_CHEST,
        Blocks.ENDER_CHEST,
        Blocks.SHULKER_BOX,
        Blocks.WHITE_SHULKER_BOX,       Blocks.ORANGE_SHULKER_BOX,
        Blocks.MAGENTA_SHULKER_BOX,     Blocks.LIGHT_BLUE_SHULKER_BOX,
        Blocks.YELLOW_SHULKER_BOX,      Blocks.LIME_SHULKER_BOX,
        Blocks.PINK_SHULKER_BOX,        Blocks.GRAY_SHULKER_BOX,
        Blocks.LIGHT_GRAY_SHULKER_BOX,  Blocks.CYAN_SHULKER_BOX,
        Blocks.PURPLE_SHULKER_BOX,      Blocks.BLUE_SHULKER_BOX,
        Blocks.BROWN_SHULKER_BOX,       Blocks.GREEN_SHULKER_BOX,
        Blocks.RED_SHULKER_BOX,         Blocks.BLACK_SHULKER_BOX
    );

    // ── Position cache ─────────────────────────────────────────────────────────
    // FIX: same as OreEspModule — scanning every frame was destroying FPS.
    private volatile List<BlockPos> cachedPositions = Collections.emptyList();
    private int lastPlayerChunkX = Integer.MIN_VALUE;
    private int lastPlayerChunkZ = Integer.MIN_VALUE;
    private int rescanCooldown   = 0;
    private static final int RESCAN_INTERVAL = 40; // ~2 s

    public ChestEspModule() {
        super("Chest ESP", "Highlights chests by type", "key.bekoxclient.toggle_chest_esp");
    }

    // ── Tick: scanning ────────────────────────────────────────────────────────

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

    private void rescanPositions(MinecraftClient client, int playerChunkX, int playerChunkZ) {
        int chunkRadius = MathUtil.chunkRadiusFromBlocks(config.maxRenderDistance);
        List<BlockPos> newList = new ArrayList<>();

        for (int cx = -chunkRadius; cx <= chunkRadius; cx++) {
            for (int cz = -chunkRadius; cz <= chunkRadius; cz++) {
                Chunk chunk = client.world.getChunk(playerChunkX + cx, playerChunkZ + cz);
                if (chunk == null) continue;
                newList.addAll(BlockUtil.findChestsInChunk(chunk, CHEST_BLOCKS));
            }
        }

        cachedPositions = Collections.unmodifiableList(newList);
    }

    // ── Render: read-only ─────────────────────────────────────────────────────

    @Override
    public void onRender(EspRenderer renderer, MatrixStack matrices,
                         VertexConsumerProvider vertexConsumers, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        BoxRenderer boxRenderer = renderer.getBoxRenderer();
        List<BlockPos> positions = cachedPositions;

        for (BlockPos pos : positions) {
            if (!isInRenderDistance(pos.getX(), pos.getY(), pos.getZ())) continue;

            Block block = client.world.getBlockState(pos).getBlock();
            if (block == Blocks.AIR) continue; // removed since last scan

            BlockEntity blockEntity = client.world.getBlockEntity(pos);
            int color = getChestColor(block, blockEntity);
            Box box = new Box(pos.getX(), pos.getY(), pos.getZ(),
                              pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
            boxRenderer.drawBox(matrices, vertexConsumers, box, color, tickDelta);
        }
    }

    @Override
    public void onEnable() {
        lastPlayerChunkX = Integer.MIN_VALUE;
        rescanCooldown   = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        cachedPositions = Collections.emptyList();
        super.onDisable();
    }

    private int getChestColor(Block block, BlockEntity blockEntity) {
        if (block == Blocks.ENDER_CHEST || blockEntity instanceof EnderChestBlockEntity) {
            return config.getChestColor("ender_chest");
        }
        if (block == Blocks.TRAPPED_CHEST) {
            return config.getChestColor("trapped_chest");
        }
        if (blockEntity instanceof ShulkerBoxBlockEntity || BlockUtil.isShulkerBox(block)) {
            return config.getChestColor("shulker_box");
        }
        return config.getChestColor("chest");
    }
}
