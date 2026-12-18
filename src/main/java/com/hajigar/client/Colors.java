package com.hajigar.client;

import java.awt.Color;

public final class Colors {
    private Colors() {}

    public static final String[] NAMES = {"Red", "Cyan", "Green", "Purple", "Orange", "White", "Rainbow"};
    private static final int[] VALUES = {0xFF3030, 0x30E0FF, 0x38E060, 0xB050FF, 0xFF9030, 0xFFFFFF};

    /** Returns 0xRRGGBB for the preset index. */
    public static int rgb(int idx) {
        if (idx >= VALUES.length) {
            return Color.HSBtoRGB((System.currentTimeMillis() % 3000L) / 3000.0F, 0.75F, 1.0F) & 0xFFFFFF;
        }
        return VALUES[Math.max(0, idx)];
    }
}
