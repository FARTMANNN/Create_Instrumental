package com.createinstrumental.client.sound;

import com.createinstrumental.music.TrumpetSamples;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

/**
 * One playing sample (attack or sustain loop) that follows the player, re-tunes to
 * the voice's target pitch every tick, and fades in and out smoothly.
 */
public class InstrumentSoundInstance extends AbstractTickableSoundInstance {
    private final Entity source;
    private final TrumpetSamples.Sample sample;
    private double targetConcertPitch;
    private float targetVolume;
    private float fadeStep;
    private static final float RELEASE_STEP = 0.35F;

    public InstrumentSoundInstance(SoundEvent event, Entity source, TrumpetSamples.Sample sample,
                                   boolean loop, float startVolume, float targetVolume, float fadeStep) {
        super(event, SoundSource.PLAYERS, source.getRandom());
        this.source = source;
        this.sample = sample;
        this.looping = loop;
        this.delay = 0;
        this.volume = startVolume;
        this.targetVolume = targetVolume;
        this.fadeStep = fadeStep;
        this.targetConcertPitch = sample.concertPitch();
        moveToSource();
    }

    public void setTargetPitch(double concertPitch) {
        this.targetConcertPitch = concertPitch;
        this.pitch = ratio();
    }

    public void setTargetVolume(float volume) {
        if (targetVolume > 0F) {
            this.targetVolume = volume;
        }
    }

    public void fadeOut() {
        this.targetVolume = 0F;
        this.fadeStep = RELEASE_STEP;
    }

    private float ratio() {
        return (float) Math.pow(2.0, (targetConcertPitch - sample.concertPitch()) / 12.0);
    }

    private void moveToSource() {
        this.x = source.getX();
        this.y = source.getEyeY();
        this.z = source.getZ();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (source.isRemoved()) {
            stop();
            return;
        }
        moveToSource();
        this.pitch = ratio();
        if (volume < targetVolume) {
            volume = Math.min(targetVolume, volume + fadeStep);
        } else if (volume > targetVolume) {
            volume = Math.max(targetVolume, volume - fadeStep);
        }
        if (targetVolume == 0F && volume <= 0.001F) {
            stop();
        }
    }
}
