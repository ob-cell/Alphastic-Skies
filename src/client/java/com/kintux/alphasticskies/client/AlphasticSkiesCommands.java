package com.kintux.alphasticskies.client;

import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class AlphasticSkiesCommands {

    private static final String TRIGGER_PHRASE = "isabelleunatarniq";

    public static void register() {
        ClientSendMessageEvents.ALLOW_CHAT.register(AlphasticSkiesCommands::onChatMessage);
    }

// silly easter egg meant for my girlfriend to see if she finds it, don't mind it if you're just checking the code out
    private static boolean onChatMessage(String message) {
        if (message.equalsIgnoreCase(TRIGGER_PHRASE)) {
            Minecraft client = Minecraft.getInstance();
            if (client.player != null) {
                client.player.sendSystemMessage(
                        Component.literal("'Hey isabelle, you're inside a minecraft mod now!! wow... :3, happy birthday if it's your birthday and have a wonderful day, I love you so much' - With love, Anis").withStyle(ChatFormatting.YELLOW)
                );
            }
            return false; 
        }
        return true; 
    }
}