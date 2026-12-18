package com.hajigar.client;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Replaces the vanilla black block outline with a colored fill + outline. */
public class BlockOverlayHandler {
    @SubscribeEvent
    public void onDrawHighlight(DrawBlockHighlightEvent event) {
        if (!Config.blockOverlay) return;
        MovingObjectPosition target = event.target;
        if (target == null || target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return;
        EntityPlayer player = event.player;
        BlockPos pos = target.getBlockPos();
        Block block = mc.theWorld.getBlockState(pos).getBlock();
        if (block.getMaterial() == Material.air || !mc.theWorld.getWorldBorder().contains(pos)) return;

        block.setBlockBoundsBasedOnState(mc.theWorld, pos);
        float pt = event.partialTicks;
        double vx = player.lastTickPosX + (player.posX - player.lastTickPosX) * pt;
        double vy = player.lastTickPosY + (player.posY - player.lastTickPosY) * pt;
        double vz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * pt;

        AxisAlignedBB bb = block.getSelectedBoundingBox(mc.theWorld, pos)
                .expand(0.002D, 0.002D, 0.002D)
                .offset(-vx, -vy, -vz);
        RenderUtil.drawBox(bb, Colors.rgb(Config.blockOverlayColor), 0.25F, 0.95F, 2.5F);
        event.setCanceled(true);
    }
}
