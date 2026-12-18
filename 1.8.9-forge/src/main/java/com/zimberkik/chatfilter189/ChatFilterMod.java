package com.zimberkik.chatfilter189;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = ChatFilterMod.MODID, name = ChatFilterMod.NAME, version = ChatFilterMod.VERSION, clientSideOnly = true, guiFactory = "com.zimberkik.chatfilter189.ChatFilterGuiFactory")
public class ChatFilterMod {
    public static final String MODID = "chatfilter189";
    public static final String NAME = "Chat Filter 1.8.9";
    public static final String VERSION = "3.0.0";

    public static KeyBinding openKey;
    public static KeyBinding toggleKey;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ChatFilterConfig.load(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new ChatFilterEvents());
        MinecraftForge.EVENT_BUS.register(this);

        openKey = new KeyBinding("key.chatfilter189.open", Keyboard.KEY_NONE, "key.categories.chatfilter189");
        toggleKey = new KeyBinding("key.chatfilter189.toggle", Keyboard.KEY_NONE, "key.categories.chatfilter189");
        
        ClientRegistry.registerKeyBinding(openKey);
        ClientRegistry.registerKeyBinding(toggleKey);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            if (openKey.isPressed()) {
                Minecraft.getMinecraft().displayGuiScreen(new ChatFilterGui());
            }
            if (toggleKey.isPressed()) {
                ChatFilterConfig.replacerEnabled = !ChatFilterConfig.replacerEnabled;
                ChatFilterConfig.save();
            }
        }
    }
}