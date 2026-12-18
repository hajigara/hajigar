package com.hajigar.client;

import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** Installs {@link LayerHitColor} into the player renderers (once per renderer instance). */
public class HitColorHandler {
    private final Set<Object> installed = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
    private boolean failed;

    @SuppressWarnings({"unchecked", "rawtypes"})
    @SubscribeEvent
    public void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (failed) return;
        RenderPlayer renderer = event.renderer;
        if (renderer == null || installed.contains(renderer)) return;
        installed.add(renderer);
        try {
            // The layer list is the only List-typed field of RendererLivingEntity.
            for (Field f : RendererLivingEntity.class.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    ((List) f.get(renderer)).add(new LayerHitColor(renderer));
                    return;
                }
            }
            failed = true;
        } catch (Throwable t) {
            failed = true;
            System.err.println("[HajigarClient] Hit color layer could not be installed: " + t);
        }
    }
}
