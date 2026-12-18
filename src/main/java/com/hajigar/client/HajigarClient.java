package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = HajigarClient.MODID, name = HajigarClient.NAME, version = HajigarClient.VERSION,
     acceptedMinecraftVersions = "[1.8.9]")
public class HajigarClient {
    public static final String MODID = "hajigarclient";
    public static final String NAME = "Hajigar Client";
    public static final String VERSION = "1.0";

    public static KeyBinding menuKey;
    public static KeyBinding zoomKey;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        Config.load();

        menuKey = new KeyBinding("Open Hajigar menu", Keyboard.KEY_RSHIFT, "Hajigar Client");
        zoomKey = new KeyBinding("Zoom", Keyboard.KEY_C, "Hajigar Client");
        ClientRegistry.registerKeyBinding(menuKey);
        ClientRegistry.registerKeyBinding(zoomKey);

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new MainMenuHandler());
        MinecraftForge.EVENT_BUS.register(new HudHandler());
        MinecraftForge.EVENT_BUS.register(new DamageTintHandler());
        MinecraftForge.EVENT_BUS.register(new MotionBlurRenderer());
        MinecraftForge.EVENT_BUS.register(new HurtCameraHandler());
        MinecraftForge.EVENT_BUS.register(new LightingHandler());
        MinecraftForge.EVENT_BUS.register(new ZoomHandler());
        MinecraftForge.EVENT_BUS.register(new HitboxHandler());
        MinecraftForge.EVENT_BUS.register(new BlockOverlayHandler());
        MinecraftForge.EVENT_BUS.register(new HitColorHandler());
        MinecraftForge.EVENT_BUS.register(new OldAnimationsHandler());
        MinecraftForge.EVENT_BUS.register(new BetterSoundsHandler());
        MinecraftForge.EVENT_BUS.register(new ChatHandler());
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (menuKey != null && menuKey.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(new HajigarMenu(null));
        }
    }
}
