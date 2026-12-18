package com.zimberkik.chatfilter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ChatFilterMod implements ClientModInitializer {
    public static KeyBinding openKey;
    public static KeyBinding toggleKey;
    public static ChatFilterConfig config;

    // Возвращаем create, так как конструктор с Text не работает
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(
            Identifier.of("chatfilter", "main")
    );

    @Override
    public void onInitializeClient() {
        config = ChatFilterConfig.load();
        ChatFilterEvents.register();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.chatfilter.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, CATEGORY));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.chatfilter.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                client.setScreen(new ChatFilterScreen(null));
            }
            while (toggleKey.wasPressed()) {
                config.replacerEnabled = !config.replacerEnabled;
                config.save();
                if (client.player != null) {
                    String status = config.replacerEnabled ? Formatting.GREEN + "ON" : Formatting.RED + "OFF";
                    client.player.sendMessage(Text.literal("[ChatFilter] Replacer: ").append(Text.literal(status)), false);
                }
            }
        });
    }
}