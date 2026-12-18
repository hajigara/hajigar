package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Auto GG (end of game) and Auto Text (on your kills). */
public class ChatHandler {
    private static final String[] GG_TRIGGERS = {
            "1st Killer", "WINNER!", "VICTORY!", "GAME OVER", "Game Over", "You won!", "has won the game"
    };

    private int ggTicks = -1;
    private int textTicks = -1;
    private long lastGG;
    private long lastText;

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (event.type == 2 || event.message == null) return; // ignore action bar
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        String text = EnumChatFormatting.getTextWithoutFormattingCodes(event.message.getUnformattedText());
        if (text == null || text.isEmpty()) return;
        long now = System.currentTimeMillis();

        if (Config.autoGG && ggTicks < 0 && now - lastGG > 15000L && !text.contains(": ")) {
            for (String trigger : GG_TRIGGERS) {
                if (text.contains(trigger)) {
                    ggTicks = 20;
                    lastGG = now;
                    break;
                }
            }
        }

        if (Config.autoText && textTicks < 0 && now - lastText > 4000L && !text.contains(": ")) {
            String me = mc.thePlayer.getName();
            boolean killedByMe = (text.contains(" by " + me) || text.contains("fighting " + me)
                    || text.contains("hands of " + me)) && !text.startsWith(me);
            if (killedByMe) {
                textTicks = 15;
                lastText = now;
            }
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) {
            ggTicks = -1;
            textTicks = -1;
            return;
        }
        if (ggTicks >= 0 && --ggTicks < 0) send(mc, Config.autoGGMessage);
        if (textTicks >= 0 && --textTicks < 0) send(mc, Config.autoTextMessage);
    }

    private void send(Minecraft mc, String message) {
        if (message == null) return;
        message = message.trim();
        if (message.isEmpty()) return;
        mc.thePlayer.sendChatMessage(message);
    }
}
