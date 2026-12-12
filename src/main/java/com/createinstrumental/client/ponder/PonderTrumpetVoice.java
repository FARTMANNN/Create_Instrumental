package com.createinstrumental.client.ponder;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.music.TrumpetSamples;
import com.createinstrumental.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Sound for the trumpet Ponder scene. Ponder is a pause screen, and paused games don't
 * tick sound instances, so the in-game {@code TrumpetVoice} (which re-tunes every tick)
 * would freeze. This plays plain master-channel sounds instead, re-started whenever the
 * scripted note changes, and stops itself as soon as the scene stops ticking it
 * (scene closed, switched, paused or restarted).
 */
@EventBusSubscriber(modid = CreateInstrumental.MOD_ID, value = Dist.CLIENT)
public final class PonderTrumpetVoice {
    private static final float[] DYNAMIC_VOLUMES = {0.25F, 0.4F, 0.55F, 0.7F, 0.85F, 1.0F};
    /** Semitones the note may drift (bending) before the loop is re-tuned. */
    private static final double RETUNE = 0.25;

    private static Object owner;
    private static SoundInstance attack;
    private static SoundInstance loop;
    private static TrumpetSamples.Sample sample;
    private static double pitch;
    private static int dynamic;
    private static int ticksSinceStart;
    private static int clientTicksSinceScene;

    private PonderTrumpetVoice() {}

    /** Called from the performer element's tick. */
    public static void tick(Object element, boolean blowing, double concertPitch, int dyn) {
        if (owner != element) {
            stop();
            owner = element;
        }
        clientTicksSinceScene = 0;
        if (!blowing) {
            stop();
            return;
        }
        if (sample == null) {
            start(concertPitch, dyn);
            return;
        }
        ticksSinceStart++;
        boolean moved = Math.abs(concertPitch - pitch) > RETUNE || dyn != dynamic;
        if (loop == null && ticksSinceStart >= sample.loopStartTicks()) {
            stopSound(attack);
            attack = null;
            retune(concertPitch, dyn);
        } else if (moved) {
            // a new note while still blowing: tongue it (fresh attack) if it jumped,
            // slide the loop if it only bent a little
            if (Math.abs(concertPitch - pitch) >= 0.9) {
                stopAll();
                start(concertPitch, dyn);
            } else {
                stopSound(attack);
                attack = null;
                retune(concertPitch, dyn);
            }
        }
    }

    private static void start(double concertPitch, int dyn) {
        sample = TrumpetSamples.nearest(concertPitch);
        pitch = concertPitch;
        dynamic = dyn;
        ticksSinceStart = 0;
        attack = play(ModSounds.TRUMPET_ATTACK.get(sample.name()).get(), false);
        loop = null;
    }

    private static void retune(double concertPitch, int dyn) {
        stopSound(loop);
        if (Math.abs(concertPitch - sample.concertPitch()) > 3.0) {
            sample = TrumpetSamples.nearest(concertPitch);
        }
        pitch = concertPitch;
        dynamic = dyn;
        loop = play(ModSounds.TRUMPET_LOOP.get(sample.name()).get(), true);
    }

    private static SoundInstance play(SoundEvent event, boolean looping) {
        float ratio = Mth.clamp((float) Math.pow(2.0, (pitch - sample.concertPitch()) / 12.0), 0.5F, 2.0F);
        float volume = DYNAMIC_VOLUMES[Mth.clamp(dynamic, 0, DYNAMIC_VOLUMES.length - 1)];
        SoundInstance instance = new SimpleSoundInstance(event.getLocation(), SoundSource.MASTER, volume, ratio,
                RandomSource.create(), looping, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        Minecraft.getInstance().getSoundManager().play(instance);
        return instance;
    }

    private static void stopSound(SoundInstance instance) {
        if (instance != null) {
            Minecraft.getInstance().getSoundManager().stop(instance);
        }
    }

    private static void stopAll() {
        stopSound(attack);
        stopSound(loop);
        attack = null;
        loop = null;
        sample = null;
    }

    public static void stop() {
        stopAll();
    }

    /** Client ticks run even while paused: if the scene has stopped ticking us, go quiet. */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (sample == null) {
            return;
        }
        if (++clientTicksSinceScene > 3) {
            stopAll();
            owner = null;
        }
    }
}
