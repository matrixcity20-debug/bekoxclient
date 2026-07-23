package com.example.beko_x_client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path configPath =
            FabricLoader.getInstance().getConfigDir().resolve("bekoxclient.json");

    public int   maxRenderDistance  = 64;
    public float fontScale          = 1.0f;
    public boolean showDistance     = true;
    public boolean showHealthBar    = true;
    /** ESP kutu çizgilerinin kalınlığı (piksel). Min: 1.0, Max: 5.0, adım: 0.5 */
    public float espLineWidth       = 2.0f;

    // FIX: disabled by default — the frustum matrix reconstruction was incorrect
    // (wrong rotation order for Minecraft's coordinate system) causing many valid
    // blocks to be culled. Also, ESP modules now use depth-test-disabled rendering,
    // so frustum culling is redundant for underground visibility.
    public boolean enableFrustumCulling = false;

    public final Map<String, Integer> oreColors   = new HashMap<>();
    public final Map<String, Integer> chestColors = new HashMap<>();
    public int playerEspColor    = 0xFFFFFFFF;
    public int playerHealthColor = 0xFF00FF00;
    public int playerNameColor   = 0xFFFFFFFF;

    public ClientConfig() {
        setDefaults();
    }

    private void setDefaults() {
        oreColors.put("coal_ore",            0xFF404040);
        oreColors.put("deepslate_coal_ore",  0xFF404040);
        oreColors.put("copper_ore",          0xFFB87333);
        oreColors.put("deepslate_copper_ore",0xFFB87333);
        oreColors.put("iron_ore",            0xFFE8E8E8);
        oreColors.put("deepslate_iron_ore",  0xFFE8E8E8);
        oreColors.put("raw_iron_block",      0xFFE8E8E8);
        oreColors.put("gold_ore",            0xFFFFD700);
        oreColors.put("deepslate_gold_ore",  0xFFFFD700);
        oreColors.put("raw_gold_block",      0xFFFFD700);
        oreColors.put("redstone_ore",        0xFFDC143C);
        oreColors.put("deepslate_redstone_ore",0xFFDC143C);
        oreColors.put("redstone_block",     0xFFDC143C);
        oreColors.put("lapis_ore",           0xFF4169E1);
        oreColors.put("deepslate_lapis_ore", 0xFF4169E1);
        oreColors.put("lapis_block",         0xFF4169E1);
        oreColors.put("diamond_ore",         0xFF00FFFF);
        oreColors.put("deepslate_diamond_ore",0xFF00FFFF);
        oreColors.put("diamond_block",       0xFF00FFFF);
        oreColors.put("emerald_ore",         0xFF50C878);
        oreColors.put("deepslate_emerald_ore",0xFF50C878);
        oreColors.put("emerald_block",       0xFF50C878);
        oreColors.put("nether_gold_ore",     0xFFFFD700);
        oreColors.put("nether_quartz_ore",   0xFFFFFFFF);
        oreColors.put("quartz_block",        0xFFFFFFFF);
        oreColors.put("ancient_debris",      0xFF8B4513);
        oreColors.put("netherite_block",     0xFF8A2BE2);

        chestColors.put("chest",        0xFF8B4513);
        chestColors.put("trapped_chest",0xFFDC143C);
        chestColors.put("ender_chest",  0xFF8A2BE2);
        chestColors.put("shulker_box",  0xFFFF69B4);
    }

    public void load() {
        if (!Files.exists(configPath)) {
            save();
            return;
        }
        try (FileReader reader = new FileReader(configPath.toFile())) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            maxRenderDistance    = json.get("maxRenderDistance").getAsInt();
            fontScale            = json.get("fontScale").getAsFloat();
            showDistance         = json.get("showDistance").getAsBoolean();
            showHealthBar        = json.get("showHealthBar").getAsBoolean();
            enableFrustumCulling = json.get("enableFrustumCulling").getAsBoolean();
            espLineWidth         = json.has("espLineWidth") ? json.get("espLineWidth").getAsFloat() : 2.0f;
            playerEspColor       = json.get("playerEspColor").getAsInt();
            playerHealthColor    = json.get("playerHealthColor").getAsInt();
            playerNameColor      = json.get("playerNameColor").getAsInt();

            if (json.has("oreColors")) {
                JsonObject oreJson = json.getAsJsonObject("oreColors");
                for (Map.Entry<String, com.google.gson.JsonElement> e : oreJson.entrySet()) {
                    oreColors.put(e.getKey(), e.getValue().getAsInt());
                }
            }
            if (json.has("chestColors")) {
                JsonObject chestJson = json.getAsJsonObject("chestColors");
                for (Map.Entry<String, com.google.gson.JsonElement> e : chestJson.entrySet()) {
                    chestColors.put(e.getKey(), e.getValue().getAsInt());
                }
            }
        } catch (IOException e) {
            BekoXClient.LOGGER.error("Failed to load config", e);
            setDefaults();
        }
    }

    public void save() {
        JsonObject json = new JsonObject();
        json.addProperty("maxRenderDistance",   maxRenderDistance);
        json.addProperty("fontScale",           fontScale);
        json.addProperty("showDistance",        showDistance);
        json.addProperty("showHealthBar",       showHealthBar);
        json.addProperty("enableFrustumCulling",enableFrustumCulling);
        json.addProperty("espLineWidth",        espLineWidth);
        json.addProperty("playerEspColor",      playerEspColor);
        json.addProperty("playerHealthColor",   playerHealthColor);
        json.addProperty("playerNameColor",     playerNameColor);

        JsonObject oreJson = new JsonObject();
        for (Map.Entry<String, Integer> e : oreColors.entrySet())   oreJson.addProperty(e.getKey(), e.getValue());
        json.add("oreColors", oreJson);

        JsonObject chestJson = new JsonObject();
        for (Map.Entry<String, Integer> e : chestColors.entrySet()) chestJson.addProperty(e.getKey(), e.getValue());
        json.add("chestColors", chestJson);

        try (FileWriter writer = new FileWriter(configPath.toFile())) {
            GSON.toJson(json, writer);
        } catch (IOException e) {
            BekoXClient.LOGGER.error("Failed to save config", e);
        }
    }

    public int getOreColor(String key)   { return oreColors.getOrDefault(key.toLowerCase(),   0xFFFFFFFF); }
    public int getChestColor(String key) { return chestColors.getOrDefault(key.toLowerCase(), 0xFFFFFFFF); }
}
