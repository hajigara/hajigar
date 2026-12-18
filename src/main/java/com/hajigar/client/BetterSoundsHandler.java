package com.hajigar.client;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Better Sounds: removes noisy ambient/weather sounds and makes the combat feedback
 * sounds (taking damage, bow, arrow hit ding) louder and clearer.
 */
public class BetterSoundsHandler {
    @SubscribeEvent
    public void onSound(PlaySoundEvent event) {
        if (!Config.betterSounds || event.sound == null || event.name == null) return;
        String name = event.name;

        if (name.startsWith("ambient.") || name.startsWith("weather.")) {
            event.result = null;
            return;
        }

        if (name.startsWith("game.player.hurt") || name.startsWith("random.bow")
                || name.startsWith("random.successful_hit") || name.startsWith("random.bowhit")) {
            ISound s = event.sound;
            float volume = Math.min(1.0F, s.getVolume() * 1.5F);
            event.result = new PositionedSoundRecord(s.getSoundLocation(), volume, s.getPitch(),
                    s.getXPosF(), s.getYPosF(), s.getZPosF());
        }
    }
}
