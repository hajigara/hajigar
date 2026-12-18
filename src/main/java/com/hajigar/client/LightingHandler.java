package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** "Lighting": full brightness by controlling the vanilla gamma setting. */
public class LightingHandler {
    private float previousGamma = 1.0F;
    private boolean captured;

    public LightingHandler() {
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (captured && mc != null && mc.gameSettings != null) {
                        mc.gameSettings.gammaSetting = previousGamma;
                        mc.gameSettings.saveOptions();
                    }
                } catch (Throwable ignored) { }
            }
        }));
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return;

        if (Config.lighting) {
            if (!captured) {
                previousGamma = Math.min(1.0F, mc.gameSettings.gammaSetting);
                captured = true;
            }
            mc.gameSettings.gammaSetting = 1000.0F;
        } else if (captured) {
            mc.gameSettings.gammaSetting = previousGamma;
            captured = false;
        } else if (mc.gameSettings.gammaSetting > 1.0F) {
            // a previous session may have saved the boosted value into options.txt
            mc.gameSettings.gammaSetting = 1.0F;
        }
    }
}
