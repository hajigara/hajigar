package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Red screen-edge flash when you take damage. */
public class DamageTintHandler {
    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !Config.damageTint) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.thePlayer.hurtTime <= 0) return;

        float max = Math.max(1, mc.thePlayer.maxHurtTime);
        float progress = Math.max(0.0F, Math.min(1.0F, (mc.thePlayer.hurtTime - event.partialTicks) / max));
        float strength = Config.damageTintStrength / 100.0F;
        int alpha = (int) (progress * strength * 190.0F);
        if (alpha <= 0) return;

        ScaledResolution sr = event.resolution;
        int w = sr.getScaledWidth();
        int h = sr.getScaledHeight();
        int edge = Math.max(30, Math.min(w, h) / 3);
        int solid = (alpha << 24) | 0xFF1010;
        int clear = 0x00FF1010;

        drawGradient(0, 0, w, edge, solid, clear);          // top
        drawGradient(0, h - edge, w, h, clear, solid);      // bottom
        // left/right: draw as horizontal fades using thin vertical strips
        int steps = 12;
        for (int i = 0; i < steps; i++) {
            float t = 1.0F - (i / (float) steps);
            int a = (int) (alpha * t * 0.8F);
            int c = (a << 24) | 0xFF1010;
            int x0 = (int) (edge * (i / (float) steps));
            int x1 = (int) (edge * ((i + 1) / (float) steps));
            Gui.drawRect(x0, 0, x1, h, c);
            Gui.drawRect(w - x1, 0, w - x0, h, c);
        }
    }

    private void drawGradient(int l, int t, int r, int b, int start, int end) {
        GradientHelper.draw(l, t, r, b, start, end);
    }
}
