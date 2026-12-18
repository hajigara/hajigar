package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/** FPS / CPS / Ping panel and keystrokes. */
public class HudHandler {
    private static final LinkedList<Long> LEFT = new LinkedList<Long>();
    private static final LinkedList<Long> RIGHT = new LinkedList<Long>();

    private static final int ACCENT = 0xFFE02B2B;
    private static final int BG = 0x99000000;
    private static final int KEY_BG = 0x88000000;
    private static final int KEY_DOWN = 0xCCE02B2B;

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!event.buttonstate) return;
        long now = System.currentTimeMillis();
        if (event.button == 0) synchronized (LEFT) { LEFT.add(now); }
        else if (event.button == 1) synchronized (RIGHT) { RIGHT.add(now); }
    }

    public static int getCps(boolean left) {
        LinkedList<Long> list = left ? LEFT : RIGHT;
        long now = System.currentTimeMillis();
        synchronized (list) {
            while (!list.isEmpty() && now - list.getFirst() > 1000L) list.removeFirst();
            return list.size();
        }
    }

    public static int getPing() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.getNetHandler() == null) return -1;
        try {
            NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
            return info == null ? -1 : info.getResponseTime();
        } catch (Exception e) {
            return -1;
        }
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;
        FontRenderer font = mc.fontRendererObj;

        drawStats(font);
        if (Config.keystrokes) drawKeys(mc, font, event.resolution.getScaledHeight());
    }

    private void drawStats(FontRenderer font) {
        List<String> lines = new ArrayList<String>();
        List<Integer> colors = new ArrayList<Integer>();
        if (Config.fps) {
            lines.add("FPS  " + Minecraft.getDebugFPS());
            colors.add(0xFFFFFFFF);
        }
        if (Config.cps) {
            lines.add("CPS  " + getCps(true) + " | " + getCps(false));
            colors.add(0xFFFFFFFF);
        }
        if (Config.ping) {
            int ping = getPing();
            lines.add("PING  " + (ping < 0 ? "--" : ping + " ms"));
            colors.add(ping < 0 ? 0xFFAAAAAA : ping < 80 ? 0xFF55FF55 : ping < 150 ? 0xFFFFFF55 : 0xFFFF5555);
        }
        if (lines.isEmpty()) return;

        int x = 6, y = 6;
        int w = font.getStringWidth("HAJIGAR CLIENT");
        for (String s : lines) w = Math.max(w, font.getStringWidth(s));
        w += 12;
        int h = 18 + lines.size() * 11;

        Gui.drawRect(x, y, x + w, y + h, BG);
        Gui.drawRect(x, y, x + w, y + 2, ACCENT);
        font.drawStringWithShadow("HAJIGAR CLIENT", x + 6, y + 5, ACCENT);
        for (int i = 0; i < lines.size(); i++) {
            font.drawStringWithShadow(lines.get(i), x + 6, y + 17 + i * 11, colors.get(i));
        }
    }

    private void drawKeys(Minecraft mc, FontRenderer font, int screenH) {
        int x = 6;
        int y = screenH - 92;
        boolean w = down(mc.gameSettings.keyBindForward.getKeyCode());
        boolean a = down(mc.gameSettings.keyBindLeft.getKeyCode());
        boolean s = down(mc.gameSettings.keyBindBack.getKeyCode());
        boolean d = down(mc.gameSettings.keyBindRight.getKeyCode());
        boolean space = down(mc.gameSettings.keyBindJump.getKeyCode());

        key(font, "W", x + 23, y, 22, 22, w);
        key(font, "A", x, y + 24, 22, 22, a);
        key(font, "S", x + 23, y + 24, 22, 22, s);
        key(font, "D", x + 46, y + 24, 22, 22, d);

        boolean lmb = Mouse.isButtonDown(0);
        boolean rmb = Mouse.isButtonDown(1);
        mouseKey(font, "LMB", getCps(true), x, y + 48, 34, 24, lmb);
        mouseKey(font, "RMB", getCps(false), x + 34, y + 48, 34, 24, rmb);

        Gui.drawRect(x, y + 74, x + 68, y + 84, space ? KEY_DOWN : KEY_BG);
        Gui.drawRect(x + 18, y + 78, x + 50, y + 80, space ? 0xFFFFFFFF : 0xFFAAAAAA);
    }

    private static boolean down(int keyCode) {
        if (keyCode == 0) return false;
        if (keyCode < 0) return Mouse.isButtonDown(keyCode + 100);
        return Keyboard.isKeyDown(keyCode);
    }

    private void key(FontRenderer font, String label, int x, int y, int w, int h, boolean pressed) {
        Gui.drawRect(x, y, x + w, y + h, pressed ? KEY_DOWN : KEY_BG);
        font.drawStringWithShadow(label, x + (w - font.getStringWidth(label)) / 2.0F, y + (h - 8) / 2.0F, 0xFFFFFFFF);
    }

    private void mouseKey(FontRenderer font, String label, int cps, int x, int y, int w, int h, boolean pressed) {
        Gui.drawRect(x, y, x + w, y + h, pressed ? KEY_DOWN : KEY_BG);
        font.drawStringWithShadow(label, x + (w - font.getStringWidth(label)) / 2.0F, y + 3, 0xFFFFFFFF);
        if (Config.cps) {
            String c = String.valueOf(cps);
            font.drawStringWithShadow(c, x + (w - font.getStringWidth(c)) / 2.0F, y + 13, 0xFFCCCCCC);
        }
    }
}
