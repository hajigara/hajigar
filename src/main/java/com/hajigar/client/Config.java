package com.hajigar.client;

import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.util.Properties;

/** All settings live here as public static fields; load/save is reflection based. */
public final class Config {
    private Config() {}

    // Visual
    public static boolean motionBlur = true;
    public static int motionBlurStrength = 35;
    public static boolean hurtCamera = true;
    public static int hurtCameraStrength = 35;
    public static boolean damageTint = true;
    public static int damageTintStrength = 60;
    public static boolean hitColor = true;
    public static int hitColorIdx = 0;
    public static boolean lighting = false;
    public static boolean zoom = true;
    public static int zoomLevelX10 = 40;

    // HUD
    public static boolean fps = true;
    public static boolean cps = true;
    public static boolean ping = true;
    public static boolean keystrokes = true;

    // World / combat visuals
    public static boolean hitbox = false;
    public static int hitboxColor = 5;
    public static boolean blockOverlay = true;
    public static int blockOverlayColor = 0;

    // Gameplay
    public static boolean oldAnimations = true;
    public static boolean betterSounds = true;
    public static boolean autoText = false;
    public static String autoTextMessage = "Hajigar Client on top!";
    public static boolean autoGG = true;
    public static String autoGGMessage = "gg";

    private static File file() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, "hajigarclient.properties");
    }

    public static void load() {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(file())) {
            p.load(in);
        } catch (Exception e) {
            return;
        }
        for (Field f : Config.class.getFields()) {
            String v = p.getProperty(f.getName());
            if (v == null) continue;
            try {
                if (f.getType() == boolean.class) f.setBoolean(null, Boolean.parseBoolean(v));
                else if (f.getType() == int.class) f.setInt(null, Integer.parseInt(v.trim()));
                else if (f.getType() == String.class) f.set(null, v);
            } catch (Exception ignored) { }
        }
        motionBlurStrength = clamp(motionBlurStrength, 0, 100);
        hurtCameraStrength = clamp(hurtCameraStrength, 0, 100);
        damageTintStrength = clamp(damageTintStrength, 0, 100);
        zoomLevelX10 = clamp(zoomLevelX10, 15, 120);
        hitboxColor = clamp(hitboxColor, 0, Colors.NAMES.length - 1);
        blockOverlayColor = clamp(blockOverlayColor, 0, Colors.NAMES.length - 1);
        hitColorIdx = clamp(hitColorIdx, 0, Colors.NAMES.length - 1);
    }

    public static void save() {
        Properties p = new Properties();
        for (Field f : Config.class.getFields()) {
            try {
                Object v = f.get(null);
                if (v != null) p.setProperty(f.getName(), String.valueOf(v));
            } catch (Exception ignored) { }
        }
        try (FileOutputStream out = new FileOutputStream(file())) {
            p.store(out, "Hajigar Client settings");
        } catch (Exception ignored) { }
    }

    public static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
