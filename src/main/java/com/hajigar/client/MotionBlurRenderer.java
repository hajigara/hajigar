package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/**
 * Temporal feedback motion blur. The previous world frame is blended over the new one
 * before the HUD is drawn, then the result is copied back into the history texture.
 */
public class MotionBlurRenderer {
    private int historyTexture = -1;
    private int textureWidth = -1;
    private int textureHeight = -1;
    private boolean hasHistory = false;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (!Config.motionBlur || Config.motionBlurStrength <= 0
                || mc.theWorld == null || mc.thePlayer == null || mc.currentScreen != null) {
            hasHistory = false;
            return;
        }

        int width = mc.displayWidth;
        int height = mc.displayHeight;
        if (width < 1 || height < 1) return;

        Framebuffer framebuffer = mc.getFramebuffer();
        if (framebuffer == null) return;

        framebuffer.bindFramebuffer(true);
        ensureTexture(width, height);

        if (hasHistory) {
            float alpha = (Config.motionBlurStrength / 100.0F) * 0.72F;
            if (alpha > 0.001F) drawHistory(width, height, alpha);
        }

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, historyTexture);
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        hasHistory = true;
    }

    private void drawHistory(int width, int height, float alpha) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);

        GL11.glViewport(0, 0, width, height);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0D, width, height, 0.0D, -1.0D, 1.0D);

        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, historyTexture);

        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, 1.0F); GL11.glVertex2f(0.0F, 0.0F);
        GL11.glTexCoord2f(1.0F, 1.0F); GL11.glVertex2f(width, 0.0F);
        GL11.glTexCoord2f(1.0F, 0.0F); GL11.glVertex2f(width, height);
        GL11.glTexCoord2f(0.0F, 0.0F); GL11.glVertex2f(0.0F, height);
        GL11.glEnd();

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        GL11.glDepthMask(true);

        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopAttrib();
    }

    private void ensureTexture(int width, int height) {
        if (historyTexture != -1 && textureWidth == width && textureHeight == height) return;

        if (historyTexture != -1) {
            GL11.glDeleteTextures(historyTexture);
            historyTexture = -1;
        }

        historyTexture = GL11.glGenTextures();
        textureWidth = width;
        textureHeight = height;

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, historyTexture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8,
                width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE,
                (java.nio.ByteBuffer) null);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        hasHistory = false;
    }
}
