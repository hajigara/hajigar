package com.hajigar.client;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.opengl.GL11;

public final class RenderUtil {
    private RenderUtil() {}

    /** Draws a box (already translated to camera space) with optional fill and an outline. */
    public static void drawBox(AxisAlignedBB bb, int rgb, float fillAlpha, float lineAlpha, float lineWidth) {
        float r = ((rgb >> 16) & 255) / 255.0F;
        float g = ((rgb >> 8) & 255) / 255.0F;
        float b = (rgb & 255) / 255.0F;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GL11.glLineWidth(lineWidth);

        if (fillAlpha > 0.0F) {
            GlStateManager.color(r, g, b, fillAlpha);
            fill(bb);
        }
        if (lineAlpha > 0.0F) {
            GlStateManager.color(r, g, b, lineAlpha);
            outline(bb);
        }

        GL11.glLineWidth(1.0F);
        GlStateManager.depthMask(true);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    private static void v(WorldRenderer wr, double x, double y, double z) {
        wr.pos(x, y, z).endVertex();
    }

    private static void fill(AxisAlignedBB bb) {
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        // bottom
        v(wr, bb.minX, bb.minY, bb.minZ); v(wr, bb.maxX, bb.minY, bb.minZ);
        v(wr, bb.maxX, bb.minY, bb.maxZ); v(wr, bb.minX, bb.minY, bb.maxZ);
        // top
        v(wr, bb.minX, bb.maxY, bb.minZ); v(wr, bb.minX, bb.maxY, bb.maxZ);
        v(wr, bb.maxX, bb.maxY, bb.maxZ); v(wr, bb.maxX, bb.maxY, bb.minZ);
        // north
        v(wr, bb.minX, bb.minY, bb.minZ); v(wr, bb.minX, bb.maxY, bb.minZ);
        v(wr, bb.maxX, bb.maxY, bb.minZ); v(wr, bb.maxX, bb.minY, bb.minZ);
        // south
        v(wr, bb.minX, bb.minY, bb.maxZ); v(wr, bb.maxX, bb.minY, bb.maxZ);
        v(wr, bb.maxX, bb.maxY, bb.maxZ); v(wr, bb.minX, bb.maxY, bb.maxZ);
        // west
        v(wr, bb.minX, bb.minY, bb.minZ); v(wr, bb.minX, bb.minY, bb.maxZ);
        v(wr, bb.minX, bb.maxY, bb.maxZ); v(wr, bb.minX, bb.maxY, bb.minZ);
        // east
        v(wr, bb.maxX, bb.minY, bb.minZ); v(wr, bb.maxX, bb.maxY, bb.minZ);
        v(wr, bb.maxX, bb.maxY, bb.maxZ); v(wr, bb.maxX, bb.minY, bb.maxZ);
        t.draw();
    }

    private static void outline(AxisAlignedBB bb) {
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        wr.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
        // bottom ring
        v(wr, bb.minX, bb.minY, bb.minZ); v(wr, bb.maxX, bb.minY, bb.minZ);
        v(wr, bb.maxX, bb.minY, bb.minZ); v(wr, bb.maxX, bb.minY, bb.maxZ);
        v(wr, bb.maxX, bb.minY, bb.maxZ); v(wr, bb.minX, bb.minY, bb.maxZ);
        v(wr, bb.minX, bb.minY, bb.maxZ); v(wr, bb.minX, bb.minY, bb.minZ);
        // top ring
        v(wr, bb.minX, bb.maxY, bb.minZ); v(wr, bb.maxX, bb.maxY, bb.minZ);
        v(wr, bb.maxX, bb.maxY, bb.minZ); v(wr, bb.maxX, bb.maxY, bb.maxZ);
        v(wr, bb.maxX, bb.maxY, bb.maxZ); v(wr, bb.minX, bb.maxY, bb.maxZ);
        v(wr, bb.minX, bb.maxY, bb.maxZ); v(wr, bb.minX, bb.maxY, bb.minZ);
        // verticals
        v(wr, bb.minX, bb.minY, bb.minZ); v(wr, bb.minX, bb.maxY, bb.minZ);
        v(wr, bb.maxX, bb.minY, bb.minZ); v(wr, bb.maxX, bb.maxY, bb.minZ);
        v(wr, bb.maxX, bb.minY, bb.maxZ); v(wr, bb.maxX, bb.maxY, bb.maxZ);
        v(wr, bb.minX, bb.minY, bb.maxZ); v(wr, bb.minX, bb.maxY, bb.maxZ);
        t.draw();
    }
}
