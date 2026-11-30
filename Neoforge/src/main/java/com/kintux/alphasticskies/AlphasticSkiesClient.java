package com.kintux.alphasticskies;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientChatEvent;

@Mod(value = AlphasticSkies.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = AlphasticSkies.MODID, value = Dist.CLIENT)
public class AlphasticSkiesClient {

    private static final String TRIGGER_PHRASE = "isabelleunatarniq";

    public AlphasticSkiesClient() {
    }

// silly easter egg meant for my girlfriend to see if she finds it, don't mind it if you're just checking the code out
    @SubscribeEvent
    static void onClientChat(ClientChatEvent event) {
        if (event.getMessage().equalsIgnoreCase(TRIGGER_PHRASE)) {
            Minecraft client = Minecraft.getInstance();
            if (client.player != null) {
                client.player.sendSystemMessage(
                        Component.literal("'Hey isabelle, you're inside a minecraft mod now!! wow... :3, happy birthday if it's your birthday and have a wonderful day, I love you so much' - With love, Anis").withStyle(ChatFormatting.YELLOW)
                );
            }
            event.setCanceled(true);
        }
    }
}