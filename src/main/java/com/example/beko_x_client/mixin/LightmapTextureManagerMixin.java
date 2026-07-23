package com.example.beko_x_client.mixin;

import com.example.beko_x_client.BekoXClient;
import com.example.beko_x_client.FullbrightModule;
import com.example.beko_x_client.ModuleManager;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Fullbright: update() içindeki gamma double değişkenini (d) yakalar
 * ve Fullbright aktifse 16.0 olarak değiştirir.
 *
 * Bu yaklaşım:
 *   - @Shadow field gerektirmez (alan adı bilinmesine gerek yok)
 *   - NativeImage.setColor() private erişimine ihtiyaç duymaz
 *   - Sadece yerel double değişkenini intercept eder → derleme güvenli
 *
 * @At("STORE") ordinal=0 → update() içindeki ilk double store talimatı,
 * bu da gamma = (Double)getGamma().getValue() atama satırına karşılık gelir.
 *
 * require=0 → bytecode imzası değişirse mod çökmez.
 */
@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {

    @ModifyVariable(
        method = "update",
        at = @At("STORE"),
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
