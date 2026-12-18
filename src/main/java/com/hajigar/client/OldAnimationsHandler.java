package com.hajigar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/** Swaps vanilla's first-person ItemRenderer for {@link OldItemRenderer} (once). */
public class OldAnimationsHandler {
    private boolean done;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (done || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.entityRenderer == null) return;
        done = true;

        try {
            Field holder = null;
            for (Field f : EntityRenderer.class.getDeclaredFields()) {
                if (f.getType() == ItemRenderer.class && !Modifier.isStatic(f.getModifiers())) {
                    holder = f;
                    break;
                }
            }
            if (holder == null) throw new IllegalStateException("ItemRenderer field not found");
            holder.setAccessible(true);
            ItemRenderer old = (ItemRenderer) holder.get(mc.entityRenderer);
            if (old == null || old instanceof OldItemRenderer) return;

            OldItemRenderer fresh = new OldItemRenderer(mc);
            // carry over the animation state (equip progress, current item, ...)
            for (Field f : ItemRenderer.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                f.set(fresh, f.get(old));
            }

            holder.set(mc.entityRenderer, fresh);
            for (Field f : Minecraft.class.getDeclaredFields()) {
                if (f.getType() == ItemRenderer.class && !Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    f.set(mc, fresh);
                }
            }
        } catch (Throwable t) {
            System.err.println("[HajigarClient] Old animations could not be installed: " + t);
        }
    }
}
