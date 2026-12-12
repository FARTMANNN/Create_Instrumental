package com.createinstrumental.client.sound;

import com.createinstrumental.music.TrumpetSamples;
import com.createinstrumental.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/**
 * Turns "blowing at this pitch" into sounds: an attack sample when the note starts,
 * then the sustain loop for as long as the player keeps blowing. When the pitch
 * moves too far from the current recording it crossfades to a closer one. Used by
 * the trombone too, until it has recordings of its own: its range sits an octave lower,
 * so the trumpet samples are played at up to half speed.
 */
public class TrumpetVoice {
    private float volume = 1.0F;
    /** Semitones a recording may be shifted before switching to a closer one. */
    private static final double MAX_SHIFT = 3.0;

    private final Entity player;
    private TrumpetSamples.Sample sample;
    private InstrumentSoundInstance attack;
    private InstrumentSoundInstance loop;
    private int ticksSinceStart;
    private double concertPitch;

    public TrumpetVoice(Entity player) {
        this.player = player;
    }

    /** Dynamics: applied to the playing note right away, fading smoothly. */
    public void setVolume(float volume) {
        this.volume = volume;
        if (attack != null) {
            attack.setTargetVolume(volume);
        }
        if (loop != null) {
            loop.setTargetVolume(volume);
        }
    }

    public boolean isSounding() {
        return sample != null;
    }

    /** Call every client tick. {@code blowing} false releases the note. */
    public void tick(boolean blowing, double concertPitch) {
        this.concertPitch = concertPitch;
        if (!blowing) {
            release();
            return;
        }
        if (sample == null) {
            startNote();
        } else if (Math.abs(concertPitch - sample.concertPitch()) > MAX_SHIFT
                && TrumpetSamples.nearest(concertPitch) != sample) {
            // (below the lowest recording, e.g. the trombone's low notes, there is nothing closer: keep shifting)
            switchSample();
        }
        ticksSinceStart++;
        if (loop == null && attack != null && ticksSinceStart >= sample.loopStartTicks()) {
            loop = play(sample, true, 0.2F * volume, 0.4F);
            attack.fadeOut();
            attack = null;
        }
        if (attack != null) {
            attack.setTargetPitch(concertPitch);
        }
        if (loop != null) {
            loop.setTargetPitch(concertPitch);
        }
    }

    private void startNote() {
        sample = TrumpetSamples.nearest(concertPitch);
        ticksSinceStart = 0;
        attack = play(sample, false, volume, 1F);
        loop = null;
    }

    private void switchSample() {
        fade(attack);
        fade(loop);
        attack = null;
        sample = TrumpetSamples.nearest(concertPitch);
        loop = play(sample, true, 0.1F * volume, 0.3F);
    }

    public void release() {
        fade(attack);
        fade(loop);
        attack = null;
        loop = null;
        sample = null;
    }

    private static void fade(InstrumentSoundInstance instance) {
        if (instance != null) {
            instance.fadeOut();
        }
    }

    private InstrumentSoundInstance play(TrumpetSamples.Sample s, boolean looping, float startVolume, float fadeStep) {
        var event = (looping ? ModSounds.TRUMPET_LOOP : ModSounds.TRUMPET_ATTACK).get(s.name()).get();
        var instance = new InstrumentSoundInstance(event, player, s, looping, startVolume, volume, fadeStep);
        instance.setTargetPitch(concertPitch);
        Minecraft.getInstance().getSoundManager().play(instance);
        return instance;
    }
}
