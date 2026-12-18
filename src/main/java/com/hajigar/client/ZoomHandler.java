package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Hold the zoom key (default C) to zoom; scroll wheel changes the level while zooming. */
public class ZoomHandler {
    private float current = 1.0F;
    private boolean active;
    private boolean sensitivityCaptured;
    private float originalSensitivity;

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();

        active = Config.zoom && HajigarClient.zoomKey != null && HajigarClient.zoomKey.isKeyDown()
                && mc.currentScreen == null && mc.thePlayer != null;
        float target = active ? Config.zoomLevelX10 / 10.0F : 1.0F;
        current += (target - current) * 0.3F;
        if (Math.abs(target - current) < 0.01F) current = target;

        if (mc.gameSettings == null) return;
        if (active) {
            if (!sensitivityCaptured) {
                originalSensitivity = mc.gameSettings.mouseSensitivity;
                sensitivityCaptured = true;
            }
            mc.gameSettings.mouseSensitivity = originalSensitivity / (1.0F + (current - 1.0F) * 0.45F);
        } else if (sensitivityCaptured) {
            mc.gameSettings.mouseSensitivity = originalSensitivity;
            sensitivityCaptured = false;
        }
    }

    @SubscribeEvent
    public void onFov(EntityViewRenderEvent.FOVModifier event) {
        if (current > 1.001F) event.fov = event.fov / current;
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!active || event.dwheel == 0) return;
        int step = event.dwheel > 0 ? 5 : -5;
        Config.zoomLevelX10 = Config.clamp(Config.zoomLevelX10 + step, 15, 120);
        event.setCanceled(true);
    }
}
