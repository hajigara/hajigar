package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

/**
 * 1.7-style "block-hit": while holding right-click with a sword you can still see the
 * swing animation. Everything else is delegated to vanilla.
 */
public class OldItemRenderer extends ItemRenderer {
    private final Minecraft mc;
    private boolean inHand;
    private float swing;

    public OldItemRenderer(Minecraft mc) {
        super(mc);
        this.mc = mc;
    }

    @Override
    public void renderItemInFirstPerson(float partialTicks) {
        EntityPlayerSP p = mc.thePlayer;
        ItemStack held = p == null ? null : p.getHeldItem();
        boolean blockHit = Config.oldAnimations && held != null
                && p.getItemInUseCount() > 0
                && held.getItemUseAction() == EnumAction.BLOCK
                && p.getSwingProgress(partialTicks) > 0.0F;

        if (!blockHit) {
            super.renderItemInFirstPerson(partialTicks);
            return;
        }

        float s = p.getSwingProgress(partialTicks);
        float sqrt = MathHelper.sqrt_float(s);
        GlStateManager.pushMatrix();
        // same "item used" translation vanilla applies for a normal swing
        GlStateManager.translate(
                -0.4F * MathHelper.sin(sqrt * (float) Math.PI),
                0.2F * MathHelper.sin(sqrt * (float) Math.PI * 2.0F),
                -0.2F * MathHelper.sin(s * (float) Math.PI));
        swing = s;
        inHand = true;
        try {
            super.renderItemInFirstPerson(partialTicks);
        } finally {
            inHand = false;
            GlStateManager.popMatrix();
        }
    }

    @Override
    public void renderItem(EntityLivingBase entity, ItemStack stack, ItemCameraTransforms.TransformType type) {
        if (inHand && type == ItemCameraTransforms.TransformType.FIRST_PERSON && swing > 0.0F) {
            // undo the vanilla block pose, add the swing rotation, redo the block pose
            GlStateManager.rotate(-60.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(80.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(-30.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.5F, -0.2F, 0.0F);

            float f = MathHelper.sin(swing * swing * (float) Math.PI);
            float f1 = MathHelper.sin(MathHelper.sqrt_float(swing) * (float) Math.PI);
            GlStateManager.rotate(f * -20.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(f1 * -20.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(f1 * -80.0F, 1.0F, 0.0F, 0.0F);

            GlStateManager.translate(-0.5F, 0.2F, 0.0F);
            GlStateManager.rotate(30.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-80.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(60.0F, 0.0F, 1.0F, 0.0F);
        }
        super.renderItem(entity, stack, type);
    }
}
