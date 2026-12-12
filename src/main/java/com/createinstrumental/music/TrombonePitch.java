package com.createinstrumental.music;

/**
 * Tenor trombone pitch maths. Written at concert pitch (no transposition).
 *
 * <p>Like the trumpet, the mouse picks one of partials 2-8 of the harmonic series (here on
 * Bb2), and the lips always lock onto a partial. Instead of valves, the slide lowers the note
 * one semitone per position: position 1 (closed) to 7 (all the way out, 6 semitones down).
 * The slide snaps to the seven positions unless Sneak is held, which gives a free glissando.
 */
public final class TrombonePitch {
    public static final int POSITIONS = 7;
    /** Open (first position) notes for partials 2-8: Bb2 F3 Bb3 D4 F4 Ab4 Bb4. */
    private static final int[] OPEN_NOTES = {46, 53, 58, 62, 65, 68, 70};

    public static int openNote(int partial) {
        return OPEN_NOTES[partial - TrumpetPitch.LOWEST_PARTIAL];
    }

    /** Slide 0..1 (closed..fully out) to a position, 1..7, fractional while gliding. */
    public static double position(double slide, boolean snap) {
        double pos = 1 + slide * (POSITIONS - 1);
        return snap ? Math.round(pos) : pos;
    }

    /** The note: lips on the nearest partial, the slide lowering it by (position - 1) semitones. */
    public static double pitch(double meter, double position) {
        return openNote(TrumpetPitch.nearestPartial(meter)) - (position - 1);
    }

    private TrombonePitch() {}
}
