package com.hajigar.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.client.GuiModList;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Custom title screen: animated dark background, big logo, flat buttons. */
public class HajigarMainMenu extends GuiScreen {
    private static class Btn {
        final String label;
        final Runnable action;
        int x, y, w, h;
        float hover;

        Btn(String label, Runnable action) {
            this.label = label;
            this.action = action;
        }

        boolean inside(int mx, int my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }

    private static final int PARTICLES = 70;
    private final float[] px = new float[PARTICLES];
    private final float[] py = new float[PARTICLES];
    private final float[] ps = new float[PARTICLES];
    private final float[] pz = new float[PARTICLES];
    private final List<Btn> buttons = new ArrayList<Btn>();
    private long openedAt;

    public HajigarMainMenu() {
        Random r = new Random(1337L);
        for (int i = 0; i < PARTICLES; i++) {
            px[i] = r.nextFloat();
            py[i] = r.nextFloat();
            ps[i] = 0.02F + r.nextFloat() * 0.05F;
            pz[i] = 1 + r.nextInt(3);
        }
    }

    @Override
    public void initGui() {
        openedAt = System.currentTimeMillis();
        buttons.clear();
        final GuiScreen self = this;
        buttons.add(new Btn("SINGLEPLAYER", new Runnable() {
            public void run() { mc.displayGuiScreen(new GuiSelectWorld(self)); }
        }));
        buttons.add(new Btn("MULTIPLAYER", new Runnable() {
            public void run() { mc.displayGuiScreen(new GuiMultiplayer(self)); }
        }));
        buttons.add(new Btn("HAJIGAR SETTINGS", new Runnable() {
            public void run() { mc.displayGuiScreen(new HajigarMenu(self)); }
        }));
        buttons.add(new Btn("OPTIONS", new Runnable() {
            public void run() { mc.displayGuiScreen(new GuiOptions(self, mc.gameSettings)); }
        }));
        buttons.add(new Btn("MODS", new Runnable() {
            public void run() { mc.displayGuiScreen(new GuiModList(self)); }
        }));
        buttons.add(new Btn("QUIT GAME", new Runnable() {
            public void run() { mc.shutdown(); }
        }));

        int bw = 200, bh = 22, gap = 5;
        int total = buttons.size() * (bh + gap) - gap;
        int startY = height / 2 - total / 2 + 24;
        for (int i = 0; i < buttons.size(); i++) {
            Btn b = buttons.get(i);
            b.w = bw;
            b.h = bh;
            b.x = width / 2 - bw / 2;
            b.y = startY + i * (bh + gap);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        long now = System.currentTimeMillis();
        float t = (now % 100000L) / 1000.0F;

        // background
        drawGradientRect(0, 0, width, height, 0xFF0B0507, 0xFF1C0709);
        for (int i = 0; i < PARTICLES; i++) {
            float y = (py[i] - t * ps[i]) % 1.0F;
            if (y < 0) y += 1.0F;
            int x = (int) (px[i] * width + Math.sin(t * 0.6F + i) * 6.0F);
            int yy = (int) (y * height);
            int size = (int) pz[i];
            int alpha = 40 + (int) (pz[i] * 30);
            Gui.drawRect(x, yy, x + size, yy + size, (alpha << 24) | 0xFF3030);
        }
        // red glow at the bottom
        drawGradientRect(0, height - height / 3, width, height, 0x00FF2020, 0x44FF2020);

        // logo
        float fade = Math.min(1.0F, (now - openedAt) / 500.0F);
        int a = (int) (255 * fade);
        int pulse = 200 + (int) (55 * Math.sin(t * 2.0F));
        int logoColor = (a << 24) | (pulse << 16) | (0x30 << 8) | 0x30;
        GlStateManager.pushMatrix();
        GlStateManager.translate(width / 2.0F, height / 2.0F - 92, 0);
        GlStateManager.scale(5.0F, 5.0F, 1.0F);
        drawCenteredString(fontRendererObj, "HAJIGAR", 0, 0, logoColor);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate(width / 2.0F, height / 2.0F - 48, 0);
        GlStateManager.scale(1.6F, 1.6F, 1.0F);
        drawCenteredString(fontRendererObj, "C L I E N T", 0, 0, (a << 24) | 0xFFFFFF);
        GlStateManager.popMatrix();
        Gui.drawRect(width / 2 - 60, height / 2 - 34, width / 2 + 60, height / 2 - 33, (a << 24) | 0xE02B2B);

        // buttons
        for (Btn b : buttons) {
            boolean over = b.inside(mouseX, mouseY);
            b.hover += ((over ? 1.0F : 0.0F) - b.hover) * 0.25F;
            int bg = blend(0xB0120A0C, 0xE0B01E24, b.hover);
            Gui.drawRect(b.x, b.y, b.x + b.w, b.y + b.h, bg);
            Gui.drawRect(b.x, b.y, b.x + 2 + (int) (b.hover * 4), b.y + b.h, 0xFFE02B2B);
            drawCenteredString(fontRendererObj, b.label, b.x + b.w / 2, b.y + (b.h - 8) / 2, 0xFFFFFFFF);
        }

        drawString(fontRendererObj, "Hajigar Client " + HajigarClient.VERSION + "  |  Minecraft 1.8.9", 6, height - 12, 0xFF888888);
        String right = "Right Shift - open menu in game";
        drawString(fontRendererObj, right, width - fontRendererObj.getStringWidth(right) - 6, height - 12, 0xFF888888);
    }

    private static int blend(int c1, int c2, float t) {
        int a = (int) (((c1 >> 24) & 255) * (1 - t) + ((c2 >> 24) & 255) * t);
        int r = (int) (((c1 >> 16) & 255) * (1 - t) + ((c2 >> 16) & 255) * t);
        int g = (int) (((c1 >> 8) & 255) * (1 - t) + ((c2 >> 8) & 255) * t);
        int b = (int) ((c1 & 255) * (1 - t) + (c2 & 255) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) return;
        for (Btn b : buttons) {
            if (b.inside(mouseX, mouseY)) {
                b.action.run();
                return;
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        // ESC must not close the title screen
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
