package com.zimberkik.chatfilter189;

import net.minecraftforge.common.config.Configuration;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatFilterConfig {
    public static Configuration config;
    public static boolean replacerEnabled = true;
    public static boolean filterSelf = false;
    
    public static List<String> spamList = new ArrayList<>();
    public static List<String> exactMatchList = new ArrayList<>();
    public static Map<String, String> replacerMap = new HashMap<>();

    public static void load(File file) {
        config = new Configuration(file);
        config.load();

        replacerEnabled = config.getBoolean("replacerEnabled", Configuration.CATEGORY_GENERAL, true, "Enable the replacer");
        filterSelf = config.getBoolean("filterSelf", Configuration.CATEGORY_GENERAL, false, "Filter your own messages");

        // Спам
        String[] spamArr = config.getStringList("spamList", Configuration.CATEGORY_GENERAL, new String[]{"discord", "telegram"}, "Spam Regex List");
        spamList.clear();
        for (String s : spamArr) spamList.add(s);

        // Точное совпадение
        String[] exactArr = config.getStringList("exactMatchList", Configuration.CATEGORY_GENERAL, new String[]{"e", "z"}, "Exact Match List");
        exactMatchList.clear();
        for (String s : exactArr) exactMatchList.add(s);

        // Замены (формат: "слово:замена")
        String[] replArr = config.getStringList("replacerMap", Configuration.CATEGORY_GENERAL, new String[]{"бля:хороший человек"}, "Replacer Rules (find:replace)");
        replacerMap.clear();
        for (String s : replArr) {
            String[] parts = s.split(":", 2);
            if (parts.length == 2) {
                replacerMap.put(parts[0], parts[1]);
            }
        }

        if (config.hasChanged()) config.save();
    }

    public static void save() {
        config.get(Configuration.CATEGORY_GENERAL, "replacerEnabled", true).set(replacerEnabled);
        config.get(Configuration.CATEGORY_GENERAL, "filterSelf", false).set(filterSelf);
        
        config.get(Configuration.CATEGORY_GENERAL, "spamList", new String[]{}).set(spamList.toArray(new String[0]));
        config.get(Configuration.CATEGORY_GENERAL, "exactMatchList", new String[]{}).set(exactMatchList.toArray(new String[0]));
        
        String[] replArr = new String[replacerMap.size()];
        int i = 0;
        for (Map.Entry<String, String> entry : replacerMap.entrySet()) {
            replArr[i++] = entry.getKey() + ":" + entry.getValue();
        }
        config.get(Configuration.CATEGORY_GENERAL, "replacerMap", new String[]{}).set(replArr);

        config.save();
    }
}