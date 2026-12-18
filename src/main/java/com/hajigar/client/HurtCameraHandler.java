package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Scales the vanilla hurt-camera shake (0-100%) by adjusting hurtTime only while the
 * frame is rendered; the real value is restored at the end of the render tick.
 */
public class HurtCameraHandler {
    private EntityLivingBase affected;
    private int originalHurtTime;
    private boolean restorePending;

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            restore();
            return;
        }

        restore();

        Minecraft mc = Minecraft.getMinecraft();
        Entity view = mc.getRenderViewEntity();
        if (!(view instanceof EntityLivingBase)) return;

        EntityLivingBase living = (EntityLivingBase) view;
        int original = living.hurtTime;
        if (original <= 0) return;

        int strength = Config.hurtCamera ? Config.clamp(Config.hurtCameraStrength, 0, 100) : 0;
        if (strength >= 100) return;

        affected = living;
        originalHurtTime = original;

        if (strength <= 0) {
            living.hurtTime = 0;
        } else {
            float partial = Math.max(0.0F, Math.min(1.0F, event.renderTickTime));
            float remaining = Math.max(0.0F, original - partial);
            living.hurtTime = Math.max(0, Math.round(partial + remaining * (strength / 100.0F)));
        }
        restorePending = true;
    }

    private void restore() {
        if (restorePending && affected != null) affected.hurtTime = originalHurtTime;
        affected = null;
        restorePending = false;
    }
}
