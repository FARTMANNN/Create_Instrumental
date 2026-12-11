package com.createinstrumental.music;

import java.util.List;

/**
 * The recorded trumpet notes the sound engine picks from. {@code concertPitch} is the
 * pitch each recording actually sounds at (MIDI, fractional = cents), so playback can
 * shift it to any target pitch. Swap these numbers when the real recordings arrive.
 */
public final class TrumpetSamples {
    /**
     * @param name           sample name used in the sound event ids (written pitch)
     * @param concertPitch   actual pitch of the recording, in MIDI semitones
     * @param loopStartTicks ticks into the attack file where the sustain loop begins
     */
    public record Sample(String name, double concertPitch, int loopStartTicks) {}

    // Placeholder: Adrian Rios trumpet from the Trumpet Collection soundfont.
    // concertPitch = root key - soundfont pitch correction.
    public static final List<Sample> ALL = List.of(
            new Sample("fs3", 55 - 0.27, 22),
            new Sample("bb3", 56 - 0.23, 23),
            new Sample("d4", 60 + 0.02, 19),
            new Sample("fs4", 64, 17),
            new Sample("bb4", 68 + 0.04, 21),
            new Sample("d5", 72 + 0.12, 10),
            new Sample("fs5", 76, 13),
            new Sample("bb5", 80 + 0.19, 21),
            new Sample("d6", 84 + 0.12, 14));

    public static Sample nearest(double concertPitch) {
        Sample best = ALL.get(0);
        for (Sample sample : ALL) {
            if (Math.abs(sample.concertPitch() - concertPitch) < Math.abs(best.concertPitch() - concertPitch)) {
                best = sample;
            }
        }
        return best;
    }

    private TrumpetSamples() {}
}
