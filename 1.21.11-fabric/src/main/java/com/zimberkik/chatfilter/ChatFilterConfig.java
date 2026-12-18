package com.zimberkik.chatfilter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatFilterConfig {
    public boolean replacerEnabled = true;
    public boolean filterSelf = false;
    
    public List<String> spamList = new ArrayList<>();
    public List<String> exactMatchList = new ArrayList<>(); // NEW EXACT MATCH LIST
    public Map<String, String> replacerMap = new HashMap<>();

    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("chatfilter.json").toFile();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static ChatFilterConfig load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                ChatFilterConfig config = GSON.fromJson(reader, ChatFilterConfig.class);
                if (config != null) return config;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return new ChatFilterConfig();
    }

    public void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(this, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}