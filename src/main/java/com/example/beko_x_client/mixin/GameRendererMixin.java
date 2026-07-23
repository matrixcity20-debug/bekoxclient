package com.example.beko_x_client.mixin;

import com.example.beko_x_client.ConfigScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * MC 1.21.4 background blur tamamen devre dışı bırakıcı.
 *
 * GameRenderer.renderBlur() — ConfigScreen açıkken iptal edilir.
 * require=0 → method adı farklı olsa bile mod çökmez.
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "renderBlur", at = @At("HEAD"), cancellable = true, require = 0)
    private void cancelBlurForConfigScreen(CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen instanceof ConfigScreen) {
            ci.cancel();
        }
    }
}
