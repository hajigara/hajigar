package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Draws player hitboxes (depth-tested like F3+B, invisible players are skipped). */
public class HitboxHandler {
    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!Config.hitbox) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        Entity view = mc.getRenderViewEntity();
        if (view == null) return;

        float pt = event.partialTicks;
        double vx = view.lastTickPosX + (view.posX - view.lastTickPosX) * pt;
        double vy = view.lastTickPosY + (view.posY - view.lastTickPosY) * pt;
        double vz = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * pt;
        int rgb = Colors.rgb(Config.hitboxColor);

        for (Object o : mc.theWorld.playerEntities) {
            EntityPlayer p = (EntityPlayer) o;
            if (p == mc.thePlayer && mc.gameSettings.thirdPersonView == 0) continue;
            if (p.isInvisible() || p.isDead) continue;
            if (view.getDistanceSqToEntity(p) > 64.0D * 64.0D) continue;

            double ex = p.lastTickPosX + (p.posX - p.lastTickPosX) * pt;
            double ey = p.lastTickPosY + (p.posY - p.lastTickPosY) * pt;
            double ez = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * pt;
            float border = p.getCollisionBorderSize();
            AxisAlignedBB bb = p.getEntityBoundingBox()
                    .expand(border, border, border)
                    .offset(ex - p.posX - vx, ey - p.posY - vy, ez - p.posZ - vz);
            RenderUtil.drawBox(bb, rgb, 0.0F, 1.0F, 2.0F);
        }
    }
}
