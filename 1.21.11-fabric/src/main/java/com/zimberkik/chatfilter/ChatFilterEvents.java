package com.zimberkik.chatfilter;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Map;
import java.util.regex.Pattern;

public class ChatFilterEvents {
    
    public static void register() {
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            String senderName = sender != null ? sender.name() : "";
            return processMessage(message, senderName);
        });

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            return processMessage(message, "SYSTEM");
        });
    }

    private static boolean processMessage(Text message, String senderName) {
        String fullMsg = message.getString();

        // Filter self
        if (senderName.equals("Zimberkik") && !ChatFilterMod.config.filterSelf) {
            return true;
        }

        // 1. EXACT MATCH (Always Active)
        for (String exact : ChatFilterMod.config.exactMatchList) {
            if (!exact.isEmpty() && fullMsg.trim().equals(exact)) {
                return false; // Destroy message
            }
        }

        // 2. SPAM (Regex)
        for (String spamRegex : ChatFilterMod.config.spamList) {
            if (!spamRegex.isEmpty()) {
                try {
                    if (Pattern.compile(spamRegex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(fullMsg).find()) {
                        return false; 
                    }
                } catch (Exception ignored) {}
            }
        }

        // 3. REPLACER (Regex)
        if (ChatFilterMod.config.replacerEnabled) {
            for (Map.Entry<String, String> entry : ChatFilterMod.config.replacerMap.entrySet()) {
                String find = entry.getKey();
                String replace = entry.getValue();

                if (!find.isEmpty()) {
                    try {
                        if (Pattern.compile(find, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(fullMsg).find()) {
                            MutableText newMessage = Text.empty();
                            newMessage.append(Text.literal("• ").setStyle(Style.EMPTY.withColor(0x39FF14)));
                            newMessage.append(Text.literal(replace).setStyle(Style.EMPTY.withColor(Formatting.WHITE)));

                            MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(newMessage);
                            return false; 
                        }
                    } catch (Exception ignored) {}
                }
            }
        }

        return true; 
    }
}