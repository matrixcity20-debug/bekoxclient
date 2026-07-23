package com.example.beko_x_client.mixin;

import com.example.beko_x_client.BekoXClient;
import com.example.beko_x_client.FullbrightModule;
import com.example.beko_x_client.ModuleManager;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {

    @Shadow
    private boolean dirty;

    @Inject(method = "update", at = @At("HEAD"), require = 0)
    private void bekox_forceDirty(float delta, CallbackInfo ci) {
        BekoXClient bx = BekoXClient.getInstance();
        if (bx == null) return;
        ModuleManager mm = bx.getModuleManager();
        if (mm == null) return;
        FullbrightModule fb = mm.getFullbrightModule();
        if (fb != null && fb.isEnabled()) {
            dirty = true;
        }
    }

    @ModifyVariable(
        method = "update",
        at = @At("HEAD"),
        ordinal = 0,
        require = 0
    )
    private double bekox_fullbright_gamma(double gamma) {
        BekoXClient bx = BekoXClient.getInstance();
        if (bx == null) return gamma;
        ModuleManager mm = bx.getModuleManager();
        if (mm == null) return gamma;
        FullbrightModule fb = mm.getFullbrightModule();
        if (fb != null && fb.isEnabled()) return 16.0;
        return gamma;
    }
}
