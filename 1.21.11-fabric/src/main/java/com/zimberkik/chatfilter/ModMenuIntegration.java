package com.zimberkik.chatfilter;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {
    
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        // Возвращаем ссылку на наш класс экрана, чтобы ModMenu знал, что открывать
        return ChatFilterScreen::new;
    }
}