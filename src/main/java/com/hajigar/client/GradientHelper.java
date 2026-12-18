package com.hajigar.client;

import net.minecraft.client.gui.Gui;

/** Gui#drawGradientRect is protected, so expose it through a tiny subclass. */
public final class GradientHelper extends Gui {
    private static final GradientHelper INSTANCE = new GradientHelper();

    private GradientHelper() {}

    public static void draw(int left, int top, int right, int bottom, int startColor, int endColor) {
        INSTANCE.drawGradientRect(left, top, right, bottom, startColor, endColor);
    }
}
