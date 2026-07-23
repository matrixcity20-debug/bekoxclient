package com.example.beko_x_client.mixin;

import com.example.beko_x_client.BekoXClient;
import com.example.beko_x_client.ModuleManager;
import com.example.beko_x_client.XRayModule;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * X-Ray: BlockModelRenderer.render() her blok modeli için çağrılır.
 * Bu, BlockRenderManager.renderBlock()'tan daha güvenilir bir injection noktasıdır —
 * 1.21.4 chunk building pipeline'ında doğrudan buradan geçilir.
 *
 * KRİTİK FIX: 1.21.4'te render() artık void döndürüyor (eski sürümlerde boolean'dı).
 * Bu nedenle CallbackInfoReturnable<Boolean> yerine düz CallbackInfo kullanılmalı.
 * require=0 bu tip uyumsuzluğunu susturmaz — crash'e yol açar.
 *
 * require = 0 → method imzası değişirse bile mod çökmez.
 */
@Mixin(BlockModelRenderer.class)
public class BlockModelRendererMixin {

    @Inject(
        method = "render",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void bekox_xray_renderModel(BlockRenderView world, BakedModel model, BlockState state,
                                        BlockPos pos, MatrixStack matrices, VertexConsumer vertices,
                                        boolean cull, Random random, long seed, int overlay,
                                        CallbackInfo ci) {
        BekoXClient bx = BekoXClient.getInstance();
        if (bx == null) return;
        ModuleManager mm = bx.getModuleManager();
        if (mm == null) return;
        XRayModule xray = mm.getXRayModule();
        if (xray == null || !xray.isEnabled()) return;

        // Maden değilse model render'ını iptal et → blok görünmez olur.
        if (!xray.isOreBlock(state.getBlock())) {
            ci.cancel();
        }
    }
}
