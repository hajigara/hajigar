package com.hajigar.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** In-game / title-screen settings menu: scrollable list of module cards. */
public class HajigarMenu extends GuiScreen {
    // ---- tiny model ----------------------------------------------------------------------
    private interface BoolGet { boolean get(); }
    private interface BoolSet { void set(boolean v); }
    private interface IntGet { int get(); }
    private interface IntSet { void set(int v); }
    private interface Fmt { String format(int v); }

    private static abstract class Extra {
        static final int H = 22;
    }

    private static class Slider extends Extra {
        final String label; final int min, max; final IntGet get; final IntSet set; final Fmt fmt;
        Slider(String label, int min, int max, IntGet get, IntSet set, Fmt fmt) {
            this.label = label; this.min = min; this.max = max; this.get = get; this.set = set; this.fmt = fmt;
        }
    }

    private static class ColorPick extends Extra {
        final IntGet get; final IntSet set;
        ColorPick(IntGet get, IntSet set) { this.get = get; this.set = set; }
    }

    private static class TextBox extends Extra {
        final String label; GuiTextField field; final TextGet get; final TextSet set;
        TextBox(String label, TextGet get, TextSet set) { this.label = label; this.get = get; this.set = set; }
    }

    private interface TextGet { String get(); }
    private interface TextSet { void set(String v); }

    private static class Card {
        final String name, hint; final BoolGet get; final BoolSet set; final List<Extra> extras = new ArrayList<Extra>();
        int y; // absolute (unscrolled) top, recomputed in layout()
        Card(String name, String hint, BoolGet get, BoolSet set) {
            this.name = name; this.hint = hint; this.get = get; this.set = set;
        }
        Card add(Extra e) { extras.add(e); return this; }
        int height() { return 30 + extras.size() * Extra.H + (extras.isEmpty() ? 0 : 4); }
    }

    // ---- state ---------------------------------------------------------------------------
    private final GuiScreen parent;
    private final List<Card> cards = new ArrayList<Card>();
    private float scroll, scrollTarget;
    private Slider dragging;
    private int panelX, panelW = 340, viewTop, viewBottom, contentHeight;
    private long openedAt;

    private static final int ACCENT = 0xFFE02B2B;

    public HajigarMenu(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        openedAt = System.currentTimeMillis();
        Keyboard.enableRepeatEvents(true);
        cards.clear();
        final Fmt pct = new Fmt() { public String format(int v) { return v + "%"; } };

        cards.add(new Card("Motion Blur", "Smooth trail on fast camera movement",
                new BoolGet() { public boolean get() { return Config.motionBlur; } },
                new BoolSet() { public void set(boolean v) { Config.motionBlur = v; } })
                .add(new Slider("Strength", 0, 100,
                        new IntGet() { public int get() { return Config.motionBlurStrength; } },
                        new IntSet() { public void set(int v) { Config.motionBlurStrength = v; } }, pct)));

        cards.add(new Card("Hurt Camera", "Scale the camera shake when you take damage",
                new BoolGet() { public boolean get() { return Config.hurtCamera; } },
                new BoolSet() { public void set(boolean v) { Config.hurtCamera = v; } })
                .add(new Slider("Strength", 0, 100,
                        new IntGet() { public int get() { return Config.hurtCameraStrength; } },
                        new IntSet() { public void set(int v) { Config.hurtCameraStrength = v; } }, pct)));

        cards.add(new Card("Keystrokes", "WASD / space / mouse buttons on screen",
                new BoolGet() { public boolean get() { return Config.keystrokes; } },
                new BoolSet() { public void set(boolean v) { Config.keystrokes = v; } }));

        cards.add(new Card("FPS", "Frames per second counter",
                new BoolGet() { public boolean get() { return Config.fps; } },
                new BoolSet() { public void set(boolean v) { Config.fps = v; } }));

        cards.add(new Card("CPS", "Clicks per second (left | right)",
                new BoolGet() { public boolean get() { return Config.cps; } },
                new BoolSet() { public void set(boolean v) { Config.cps = v; } }));

        cards.add(new Card("Ping", "Server latency, color coded",
                new BoolGet() { public boolean get() { return Config.ping; } },
                new BoolSet() { public void set(boolean v) { Config.ping = v; } }));

        cards.add(new Card("Old Animations", "1.7 block-hit: swing while blocking with a sword",
                new BoolGet() { public boolean get() { return Config.oldAnimations; } },
                new BoolSet() { public void set(boolean v) { Config.oldAnimations = v; } }));

        cards.add(new Card("Better Sounds", "Mutes ambient/weather noise, louder combat sounds",
                new BoolGet() { public boolean get() { return Config.betterSounds; } },
                new BoolSet() { public void set(boolean v) { Config.betterSounds = v; } }));

        cards.add(new Card("Auto Text", "Sends a message when you kill a player",
                new BoolGet() { public boolean get() { return Config.autoText; } },
                new BoolSet() { public void set(boolean v) { Config.autoText = v; } })
                .add(new TextBox("Message",
                        new TextGet() { public String get() { return Config.autoTextMessage; } },
                        new TextSet() { public void set(String v) { Config.autoTextMessage = v; } })));

        cards.add(new Card("Auto GG", "Sends a message when the game ends",
                new BoolGet() { public boolean get() { return Config.autoGG; } },
                new BoolSet() { public void set(boolean v) { Config.autoGG = v; } })
                .add(new TextBox("Message",
                        new TextGet() { public String get() { return Config.autoGGMessage; } },
                        new TextSet() { public void set(String v) { Config.autoGGMessage = v; } })));

        cards.add(new Card("Hitbox", "Show player hitboxes",
                new BoolGet() { public boolean get() { return Config.hitbox; } },
                new BoolSet() { public void set(boolean v) { Config.hitbox = v; } })
                .add(new ColorPick(
                        new IntGet() { public int get() { return Config.hitboxColor; } },
                        new IntSet() { public void set(int v) { Config.hitboxColor = v; } })));

        cards.add(new Card("Block Overlay", "Colored fill + outline on the targeted block",
                new BoolGet() { public boolean get() { return Config.blockOverlay; } },
                new BoolSet() { public void set(boolean v) { Config.blockOverlay = v; } })
                .add(new ColorPick(
                        new IntGet() { public int get() { return Config.blockOverlayColor; } },
                        new IntSet() { public void set(int v) { Config.blockOverlayColor = v; } })));

        cards.add(new Card("Damage Tint", "Red screen-edge flash when you get hurt",
                new BoolGet() { public boolean get() { return Config.damageTint; } },
                new BoolSet() { public void set(boolean v) { Config.damageTint = v; } })
                .add(new Slider("Intensity", 0, 100,
                        new IntGet() { public int get() { return Config.damageTintStrength; } },
                        new IntSet() { public void set(int v) { Config.damageTintStrength = v; } }, pct)));

        cards.add(new Card("Hit Color", "Colored flash on players when they get hit",
                new BoolGet() { public boolean get() { return Config.hitColor; } },
                new BoolSet() { public void set(boolean v) { Config.hitColor = v; } })
                .add(new ColorPick(
                        new IntGet() { public int get() { return Config.hitColorIdx; } },
                        new IntSet() { public void set(int v) { Config.hitColorIdx = v; } })));

        cards.add(new Card("Lighting", "Full brightness everywhere",
                new BoolGet() { public boolean get() { return Config.lighting; } },
                new BoolSet() { public void set(boolean v) { Config.lighting = v; } }));

        cards.add(new Card("Zoom", "Hold C to zoom, scroll to change level",
                new BoolGet() { public boolean get() { return Config.zoom; } },
                new BoolSet() { public void set(boolean v) { Config.zoom = v; } })
                .add(new Slider("Zoom level", 15, 120,
                        new IntGet() { public int get() { return Config.zoomLevelX10; } },
                        new IntSet() { public void set(int v) { Config.zoomLevelX10 = v; } },
                        new Fmt() { public String format(int v) { return (v / 10) + "." + (v % 10) + "x"; } })));

        // text fields
        int id = 0;
        for (Card c : cards) {
            for (Extra e : c.extras) {
                if (e instanceof TextBox) {
                    TextBox tb = (TextBox) e;
                    tb.field = new GuiTextField(id++, fontRendererObj, 0, 0, 180, 16);
                    tb.field.setMaxStringLength(100);
                    tb.field.setText(tb.get.get());
                }
            }
        }
        layout();
    }

    private void layout() {
        panelX = width / 2 - panelW / 2;
        viewTop = 40;
        viewBottom = height - 22;
        int y = 0;
        for (Card c : cards) {
            c.y = y;
            y += c.height() + 6;
        }
        contentHeight = y;
    }

    private float maxScroll() {
        return Math.max(0, contentHeight - (viewBottom - viewTop) + 4);
    }

    // ---- drawing -------------------------------------------------------------------------
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (mc.theWorld != null) drawDefaultBackground();
        else drawGradientRect(0, 0, width, height, 0xFF0B0507, 0xFF1C0709);

        scrollTarget = Math.max(0, Math.min(maxScroll(), scrollTarget));
        scroll += (scrollTarget - scroll) * 0.35F;

        int top = 14;
        Gui.drawRect(panelX, top, panelX + panelW, height - 8, 0xEE0E0809);
        Gui.drawRect(panelX, top, panelX + panelW, top + 3, ACCENT);
        drawCenteredString(fontRendererObj, "HAJIGAR CLIENT", width / 2, top + 10, ACCENT);
        drawCenteredString(fontRendererObj, "Settings", width / 2, top + 21, 0xFFBBBBBB);

        ScaledResolution sr = new ScaledResolution(mc);
        int f = sr.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(panelX * f, (height - viewBottom) * f, panelW * f, (viewBottom - viewTop) * f);

        for (Card c : cards) {
            int cy = viewTop + c.y - (int) scroll;
            int ch = c.height();
            if (cy + ch < viewTop || cy > viewBottom) {
                hideFields(c);
                continue;
            }
            int cx = panelX + 8, cw = panelW - 16;
            boolean on = c.get.get();
            boolean overHeader = mouseX >= cx && mouseX <= cx + cw && mouseY >= cy && mouseY <= cy + 30
                    && mouseY >= viewTop && mouseY <= viewBottom;
            Gui.drawRect(cx, cy, cx + cw, cy + ch, overHeader ? 0xFF241214 : 0xFF190D0F);
            Gui.drawRect(cx, cy, cx + 2, cy + ch, on ? ACCENT : 0xFF444444);
            fontRendererObj.drawStringWithShadow(c.name, cx + 9, cy + 6, 0xFFFFFFFF);
            fontRendererObj.drawString(c.hint, cx + 9, cy + 17, 0xFF8C8C8C);

            // toggle pill
            int px = cx + cw - 36, py = cy + 8;
            Gui.drawRect(px, py, px + 28, py + 14, on ? 0xFF2E9E4A : 0xFF5A2A2A);
            int knob = on ? px + 16 : px + 2;
            Gui.drawRect(knob, py + 2, knob + 10, py + 12, 0xFFEEEEEE);

            int ey = cy + 32;
            for (Extra e : c.extras) {
                drawExtra(e, cx + 9, ey, cw - 18, mouseX, mouseY);
                ey += Extra.H;
            }
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        // scrollbar
        if (maxScroll() > 0) {
            int trackH = viewBottom - viewTop;
            int barH = Math.max(20, (int) (trackH * (trackH / (float) contentHeight)));
            int barY = viewTop + (int) ((trackH - barH) * (scroll / maxScroll()));
            Gui.drawRect(panelX + panelW - 5, barY, panelX + panelW - 2, barY + barH, 0xAAE02B2B);
        }

        drawCenteredString(fontRendererObj, "Right Shift closes  |  settings save automatically",
                width / 2, height - 18, 0xFF777777);
    }

    private void hideFields(Card c) {
        for (Extra e : c.extras) {
            if (e instanceof TextBox) {
                TextBox tb = (TextBox) e;
                tb.field.yPosition = -100;
            }
        }
    }

    private void drawExtra(Extra e, int x, int y, int w, int mouseX, int mouseY) {
        if (e instanceof Slider) {
            Slider s = (Slider) e;
            int v = s.get.get();
            fontRendererObj.drawString(s.label, x, y + 4, 0xFFD0D0D0);
            int bx = x + 80, bw = w - 80 - 44;
            Gui.drawRect(bx, y + 7, bx + bw, y + 11, 0xFF3A3A3A);
            int fill = (int) (bw * (v - s.min) / (float) (s.max - s.min));
            Gui.drawRect(bx, y + 7, bx + fill, y + 11, 0xFFB51F2A);
            Gui.drawRect(bx + fill - 2, y + 4, bx + fill + 2, y + 14, 0xFFFF5555);
            fontRendererObj.drawString(s.fmt.format(v), bx + bw + 8, y + 4, 0xFFFFFFFF);
        } else if (e instanceof ColorPick) {
            ColorPick cp = (ColorPick) e;
            int idx = cp.get.get();
            fontRendererObj.drawString("Color", x, y + 4, 0xFFD0D0D0);
            int bx = x + 80, bw = 110;
            Gui.drawRect(bx, y, bx + bw, y + 16, 0xFF2A1A1C);
            Gui.drawRect(bx + 3, y + 3, bx + 13, y + 13, 0xFF000000 | Colors.rgb(idx));
            fontRendererObj.drawString(Colors.NAMES[idx] + "  (click)", bx + 18, y + 4, 0xFFFFFFFF);
        } else if (e instanceof TextBox) {
            TextBox tb = (TextBox) e;
            fontRendererObj.drawString(tb.label, x, y + 4, 0xFFD0D0D0);
            tb.field.xPosition = x + 80;
            tb.field.yPosition = y;
            tb.field.width = w - 80;
            tb.field.drawTextBox();
        }
    }

    // ---- input ---------------------------------------------------------------------------
    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scrollTarget -= Integer.signum(wheel) * 36;
            scrollTarget = Math.max(0, Math.min(maxScroll(), scrollTarget));
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        for (Card c : cards) {
            for (Extra e : c.extras) {
                if (e instanceof TextBox) {
                    TextBox tb = (TextBox) e;
                    if (mouseY >= viewTop && mouseY <= viewBottom) tb.field.mouseClicked(mouseX, mouseY, mouseButton);
                    else tb.field.setFocused(false);
                }
            }
        }
        if (mouseButton != 0 || mouseY < viewTop || mouseY > viewBottom) return;

        for (Card c : cards) {
            int cy = viewTop + c.y - (int) scroll;
            int cx = panelX + 8, cw = panelW - 16;
            if (mouseX < cx || mouseX > cx + cw || mouseY < cy || mouseY > cy + c.height()) continue;

            if (mouseY <= cy + 30) {
                c.set.set(!c.get.get());
                Config.save();
                return;
            }
            int ey = cy + 32;
            for (Extra e : c.extras) {
                if (mouseY >= ey && mouseY <= ey + Extra.H) {
                    if (e instanceof Slider) {
                        dragging = (Slider) e;
                        dragSlider(mouseX, cx + 9);
                    } else if (e instanceof ColorPick) {
                        ColorPick cp = (ColorPick) e;
                        cp.set.set((cp.get.get() + 1) % Colors.NAMES.length);
                        Config.save();
                    }
                    return;
                }
                ey += Extra.H;
            }
            return;
        }
    }

    private void dragSlider(int mouseX, int x) {
        if (dragging == null) return;
        int cw = panelW - 16;
        int bx = x + 80, bw = cw - 18 - 80 - 44;
        float t = Math.max(0.0F, Math.min(1.0F, (mouseX - bx) / (float) bw));
        dragging.set.set(dragging.min + Math.round(t * (dragging.max - dragging.min)));
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (dragging != null) dragSlider(mouseX, panelX + 8 + 9);
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (dragging != null) {
            dragging = null;
            Config.save();
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        for (Card c : cards) {
            for (Extra e : c.extras) {
                if (e instanceof TextBox) {
                    TextBox tb = (TextBox) e;
                    if (tb.field.isFocused()) {
                        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN) {
                            tb.field.setFocused(false);
                        } else {
                            tb.field.textboxKeyTyped(typedChar, keyCode);
                            tb.set.set(tb.field.getText());
                        }
                        return;
                    }
                }
            }
        }
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == HajigarClient.menuKey.getKeyCode()) {
            mc.displayGuiScreen(parent);
        }
    }

    @Override
    public void updateScreen() {
        for (Card c : cards) {
            for (Extra e : c.extras) {
                if (e instanceof TextBox) ((TextBox) e).field.updateCursorCounter();
            }
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        Config.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
