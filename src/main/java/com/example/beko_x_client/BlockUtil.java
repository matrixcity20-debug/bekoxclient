package com.example.beko_x_client;

import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class BlockUtil {
    private BlockUtil() {}

    public static List<BlockPos> findOresInChunk(Chunk chunk, Set<Block> oreBlocks) {
        List<BlockPos> result = new ArrayList<>();
        if (chunk == null) return result;

        int startX  = chunk.getPos().getStartX();
        int startZ  = chunk.getPos().getStartZ();
        int bottomY = chunk.getBottomY();
        // 1.21.4: chunk.getTopY() removed — derive from countVerticalSections()
        int topY    = bottomY + chunk.countVerticalSections() * 16;

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = bottomY; y < topY; y++) {
                    BlockPos pos = new BlockPos(startX + x, y, startZ + z);
                    Block block = chunk.getBlockState(pos).getBlock();
                    if (oreBlocks.contains(block)) {
                        result.add(pos);
                    }
                }
            }
        }
        return result;
    }

    public static List<BlockPos> findChestsInChunk(Chunk chunk, Set<Block> chestBlocks) {
        List<BlockPos> result = new ArrayList<>();
        if (chunk == null) return result;

        for (BlockPos pos : chunk.getBlockEntityPositions()) {
            BlockEntity blockEntity = chunk.getBlockEntity(pos);
            if (blockEntity instanceof ChestBlockEntity
                    || blockEntity instanceof EnderChestBlockEntity
                    || blockEntity instanceof ShulkerBoxBlockEntity) {
                Block block = chunk.getBlockState(pos).getBlock();
                if (chestBlocks.contains(block) || isShulkerBox(block)) {
                    result.add(pos);
                }
            }
        }
        return result;
    }

    public static String getOreKey(Block block) {
        return block.getTranslationKey()
                .replace("block.minecraft.", "")
                .replace("_ore", "")
                .replace("_block", "")
                .replace("deepslate_", "")
                .replace("raw_", "")
                .replace("nether_", "")
                .toLowerCase();
    }

    public static boolean isShulkerBox(Block block) {
        return block.getTranslationKey().toLowerCase().contains("shulker_box");
    }
}
