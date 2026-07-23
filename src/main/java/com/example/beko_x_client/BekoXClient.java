package com.example.beko_x_client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BekoXClient implements ClientModInitializer {
    public static final String MOD_ID = "bekoxclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static BekoXClient instance;

    // Fields are NOT initialized here as field initializers — they run before
    // onInitializeClient(), so BekoXClient.getInstance() would still be null
    // when EspModule constructors call it. Initialize everything in
    // onInitializeClient() AFTER instance = this.
    private ClientConfig config;
    private EspRenderer espRenderer;
    private KeybindManager keybindManager;
    private ModuleManager moduleManager;
    private RenderEventHandler renderEventHandler;

    @Override
    public void onInitializeClient() {
        // Must be first — EspModule constructors call BekoXClient.getInstance()
        instance = this;

        LOGGER.info("Beko X Client initializing...");

        config = new ClientConfig();
        config.load();

        espRenderer = new EspRenderer();
        keybindManager = new KeybindManager();

        // registerKeybindings() ÖNCE çalışmalı — registerModules() içindeki
        // registerModuleKeybinds() çağrısı keyBindings listesini dolu bekler.
        // Eski sırada keyBindings boş olduğu için hiçbir modüle tuş atanmıyordu.
        keybindManager.registerKeybindings();

        // ModuleManager creates EspModule subclasses whose constructors call
        // BekoXClient.getInstance().getConfig() — instance must be set by now.
        moduleManager = new ModuleManager();
        moduleManager.registerModules();

        renderEventHandler = new RenderEventHandler(espRenderer, moduleManager);
        WorldRenderEvents.AFTER_ENTITIES.register(renderEventHandler::onWorldRender);

        // 1.21.4: DrawContext constructor is private — flush queued 2D text labels here
        // where the HUD render pass provides a real DrawContext.
        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
                espRenderer.getTextRenderer().flush(drawContext));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            keybindManager.handleKeyPresses(client);
            moduleManager.onTick(client);
        });

        LOGGER.info("Beko X Client initialized successfully!");
    }

    public static BekoXClient getInstance() {
        return instance;
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }

    public KeybindManager getKeybindManager() {
        return keybindManager;
    }

    public EspRenderer getEspRenderer() {
        return espRenderer;
    }

    public ClientConfig getConfig() {
        return config;
    }
}
