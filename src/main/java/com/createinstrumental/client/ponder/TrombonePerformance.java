package com.createinstrumental.client.ponder;

import com.createinstrumental.music.TrombonePitch;

/**
 * Scripted input for the trombone Ponder scene: everything the trumpet's has (meter, blowing,
 * bending, dynamics) plus the slide, eased towards {@link #slideTarget}.
 */
public class TrombonePerformance extends TrumpetPerformance {
    /** Slide position targets and state, 1 (closed) .. 7 (all the way out). */
    public double slideTarget = 1;
    public double slide = 1;
    public double slidePrevious = 1;
    public int slideMovedAgo = 100;
    public int slideDirection;
    private double lastSlideTarget = 1;

    @Override
    public void tick() {
        super.tick();
        slideMovedAgo++;
        if (slideTarget != lastSlideTarget) {
            slideDirection = slideTarget > lastSlideTarget ? 1 : -1;
            slideMovedAgo = 0;
            lastSlideTarget = slideTarget;
        }
        slidePrevious = slide;
        slide += (slideTarget - slide) * (bending ? 0.12 : 0.45);
    }

    public double slide(float partialTicks) {
        return slidePrevious + (slide - slidePrevious) * partialTicks;
    }

    /** The position the pitch uses: snapped unless gliding. */
    public double position() {
        return bending ? slide : Math.round(slide);
    }

    @Override
    public int lowering() {
        return (int) Math.round(position() - 1);
    }

    @Override
    public double writtenPitch() {
        return TrombonePitch.pitch(meter, position());
    }

    @Override
    public double concertPitch() {
        return writtenPitch();
    }
}
