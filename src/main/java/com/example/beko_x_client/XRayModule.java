package com.example.beko_x_client;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

import java.util.Set;

public class XRayModule extends Module {

    /** Aynı liste OreEspModule ile tutarlı olsun. */
    public static final Set<Block> ORE_BLOCKS = Set.of(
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

    public XRayModule() {
        super("X-Ray", "Madenleri duvarların arkasında gösterir", "key.bekoxclient.toggle_xray");
    }

    /** Mixin (BlockRenderManagerMixin) bu metodu kullanır. */
    public boolean isOreBlock(Block block) {
        return ORE_BLOCKS.contains(block);
    }

    @Override
    public void onEnable() {
        sendMessage("X-Ray enabled");
        reloadChunks();
    }

    @Override
    public void onDisable() {
        sendMessage("X-Ray disabled");
        reloadChunks();
    }

    /**
     * Tüm chunk section'larını yeniden build etmeye zorlar.
     *
     * reload()  → tüm VBO'ları temizler, hepsini dirty olarak işaretler
     *             (yeraltı dahil tüm section'lar için zorunlu).
     * scheduleTerrainUpdate() → view frustum dışındaki (kamera görüş alanı
     *             dışındaki) section'lar için ek dirty flag atar; reload()
     *             zaten bunu kapsasa da çift tetikleyici güvenli.
     *
     * İki çağrı da client.execute() ile main-thread'e ertelenir.
     */
    private void reloadChunks() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.worldRenderer == null) return;
        client.execute(() -> {
            client.worldRenderer.reload();
        });
    }

    @Override public void onTick(MinecraftClient client) {}

    @Override
    public void onRender(EspRenderer renderer, MatrixStack matrices,
                         VertexConsumerProvider vertexConsumers, float tickDelta) {}
}
