package com.createinstrumental.music;

/**
 * Pitch maths for a B-flat trumpet, all in written pitch.
 *
 * <p>The meter is split into equal bands, one per partial (harmonic), from the
 * 2nd partial at the bottom to the 8th at the top. Each band's centre is that
 * partial's exact open note; between centres the pitch slides smoothly.
 */
public final class TrumpetPitch {
    public static final int LOWEST_PARTIAL = 2;
    public static final int HIGHEST_PARTIAL = 8;
    public static final int PARTIAL_COUNT = HIGHEST_PARTIAL - LOWEST_PARTIAL + 1;

    /** Written MIDI note of each open partial, 2nd to 8th: C4 G4 C5 E5 G5 Bb5 C6. */
    private static final int[] OPEN_NOTES = {60, 67, 72, 76, 79, 82, 84};
    private static final String[] NAMES = {"C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B"};

    /** Meter position (0 bottom .. 1 top) of a partial's exact pitch. */
    public static double meterPosition(int partial) {
        return (partial - LOWEST_PARTIAL + 0.5) / PARTIAL_COUNT;
    }

    public static int openNote(int partial) {
        return OPEN_NOTES[partial - LOWEST_PARTIAL];
    }

    /** Partial whose band the meter position falls in. */
    public static int nearestPartial(double meter) {
        int index = (int) Math.floor(meter * PARTIAL_COUNT);
        return LOWEST_PARTIAL + Math.max(0, Math.min(PARTIAL_COUNT - 1, index));
    }

    /** Semitones the pressed valves lower the note: valve 1 = 2, valve 2 = 1, valve 3 = 3. */
    public static int valveLowering(boolean v1, boolean v2, boolean v3) {
        return (v1 ? 2 : 0) + (v2 ? 1 : 0) + (v3 ? 3 : 0);
    }

    /**
     * Written pitch for a meter position and valve combination. Pitch slides
     * smoothly between neighbouring partials (no snapping).
     */
    public static double writtenPitch(double meter, int valveLowering) {
        double f = Math.max(0.0, Math.min(PARTIAL_COUNT - 1.0, meter * PARTIAL_COUNT - 0.5));
        int i = (int) Math.floor(f);
        double t = f - i;
        double open = i + 1 < PARTIAL_COUNT
                ? OPEN_NOTES[i] + (OPEN_NOTES[i + 1] - OPEN_NOTES[i]) * t
                : OPEN_NOTES[i];
        return open - valveLowering;
    }

    /** Written pitch snapped to the partial whose band the meter is in. */
    public static double snappedPitch(double meter, int valveLowering) {
        return openNote(nearestPartial(meter)) - valveLowering;
    }

    /** A B-flat trumpet sounds a whole tone below written pitch. */
    public static double toConcert(double writtenPitch) {
        return writtenPitch - 2.0;
    }

    public static String noteName(int midi) {
        return NAMES[Math.floorMod(midi, 12)] + (Math.floorDiv(midi, 12) - 1);
    }

    private TrumpetPitch() {}
}
