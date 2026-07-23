package com.example.beko_x_client;

import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final OreEspModule oreEspModule;
    private final PlayerEspModule playerEspModule;
    private final ChestEspModule chestEspModule;
    private final XRayModule xRayModule;
    private final FullbrightModule fullbrightModule;

    public ModuleManager() {
        this.oreEspModule     = new OreEspModule();
        this.playerEspModule  = new PlayerEspModule();
        this.chestEspModule   = new ChestEspModule();
        this.xRayModule       = new XRayModule();
        this.fullbrightModule = new FullbrightModule();
    }

    public void registerModules() {
        modules.add(oreEspModule);
        modules.add(playerEspModule);
        modules.add(chestEspModule);
        modules.add(xRayModule);
        modules.add(fullbrightModule);
        
        BekoXClient.getInstance().getKeybindManager().registerModuleKeybinds(modules);
        BekoXClient.LOGGER.info("Registered " + modules.size() + " modules");
    }

    public void onTick(MinecraftClient client) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick(client);
            }
        }
    }

    public void onRender(com.example.beko_x_client.EspRenderer renderer, net.minecraft.client.util.math.MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider vertexConsumers, float tickDelta) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onRender(renderer, matrices, vertexConsumers, tickDelta);
            }
        }
    }

    public List<Module> getModules() {
        return modules;
    }

    public <T extends Module> T getModule(Class<T> clazz) {
        for (Module module : modules) {
            if (clazz.isInstance(module)) {
                return clazz.cast(module);
            }
        }
        return null;
    }

    public OreEspModule getOreEspModule() {
        return oreEspModule;
    }

    public PlayerEspModule getPlayerEspModule() {
        return playerEspModule;
    }

    public ChestEspModule getChestEspModule() {
        return chestEspModule;
    }

    public XRayModule getXRayModule() {
        return xRayModule;
    }

    public FullbrightModule getFullbrightModule() {
        return fullbrightModule;
    }
}