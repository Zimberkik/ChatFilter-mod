package com.zimberkik.chatfilter189;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Map;
import java.util.regex.Pattern;

public class ChatFilterEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onChatReceived(ClientChatReceivedEvent event) {
        String fullMsg = event.message.getUnformattedText();

        // Фильтр себя
        if (fullMsg.contains("Zimberkik") && !ChatFilterConfig.filterSelf) {
            return;
        }

        // 1. Точное совпадение (Exact Match)
        for (String exact : ChatFilterConfig.exactMatchList) {
            if (!exact.isEmpty() && fullMsg.trim().equals(exact)) {
                event.setCanceled(true);
                return;
            }
        }

        // 2. Спам (Regex)
        for (String spamRegex : ChatFilterConfig.spamList) {
            if (!spamRegex.isEmpty()) {
                try {
                    if (Pattern.compile(spamRegex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(fullMsg).find()) {
                        event.setCanceled(true);
                        return;
                    }
                } catch (Exception ignored) {}
            }
        }

        // 3. Замена (Regex)
        if (ChatFilterConfig.replacerEnabled) {
            for (Map.Entry<String, String> entry : ChatFilterConfig.replacerMap.entrySet()) {
                String find = entry.getKey();
                String replace = entry.getValue();

                if (!find.isEmpty()) {
                    try {
                        if (Pattern.compile(find, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(fullMsg).find()) {
                            event.setCanceled(true);
                            // В 1.8.9 нет HEX цветов напрямую в чате, используем зеленый (a) для точки
                            ChatComponentText newMessage = new ChatComponentText("§a• §f" + replace);
                            Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(newMessage);
                            return;
                        }
                    } catch (Exception ignored) {}
                }
            }
        }
    }
}