package com.example.beko_x_client.mixin;

import com.example.beko_x_client.BekoXClient;
import com.example.beko_x_client.ModuleManager;
import com.example.beko_x_client.XRayModule;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * X-Ray: Chunk oluşturma sırasında maden olmayan blokların render'ını iptal eder.
 * 1.21.4'te renderBlock void döndürür → CallbackInfo (Returnable değil).
 * require=0 → Metot imzası farklı olsa bile mod çökmez.
 */
@Mixin(BlockRenderManager.class)
public class BlockRenderManagerMixin {

    @Inject(
        method = "renderBlock",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void bekox_xray_renderBlock(BlockState state, BlockPos pos, BlockRenderView world,
                                        MatrixStack matrices, VertexConsumer vertexConsumer,
                                        boolean cull, Random random,
                                        CallbackInfo ci) {
        BekoXClient bx = BekoXClient.getInstance();
        if (bx == null) return;
        ModuleManager mm = bx.getModuleManager();
        if (mm == null) return;
        XRayModule xray = mm.getXRayModule();
        if (xray == null || !xray.isEnabled()) return;

        // Maden değilse render'ı iptal et.
        if (!xray.isOreBlock(state.getBlock())) {
            ci.cancel();
        }
    }
}
