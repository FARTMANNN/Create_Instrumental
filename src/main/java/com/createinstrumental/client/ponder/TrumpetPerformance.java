package com.createinstrumental.client.ponder;

import com.createinstrumental.music.TrumpetPitch;

/**
 * The scripted "player input" for the trumpet Ponder scene: where the meter is, which
 * valves are down, whether the player is blowing, bending or playing loud. Instructions
 * set the targets; the performer element eases towards them every tick.
 */
public class TrumpetPerformance {
    public double meterTarget = TrumpetPitch.meterPosition(4);
    public double meter = meterTarget;
    public final boolean[] valveDown = new boolean[3];
    public final float[] valves = new float[3];
    public final float[] valvesPrevious = new float[3];
    public boolean blowing;
    public boolean bending;
    public int dynamic = 3;
    public int ticks;
    /** Ticks since the meter target or dynamic last changed, for the input panel's arrows. */
    public int meterMovedAgo = 100;
    public int meterDirection;
    public int scrolledAgo = 100;
    public int scrollDirection;
    private double lastMeterTarget = meterTarget;
    private int lastDynamic = dynamic;

    public void tick() {
        ticks++;
        meterMovedAgo++;
        scrolledAgo++;
        if (meterTarget != lastMeterTarget) {
            meterDirection = meterTarget > lastMeterTarget ? 1 : -1;
            meterMovedAgo = 0;
            lastMeterTarget = meterTarget;
        }
        if (dynamic != lastDynamic) {
            scrollDirection = dynamic > lastDynamic ? 1 : -1;
            scrolledAgo = 0;
            lastDynamic = dynamic;
        }
        meter += (meterTarget - meter) * (bending ? 0.08 : 0.3);
        for (int i = 0; i < 3; i++) {
            valvesPrevious[i] = valves[i];
            float target = valveDown[i] ? 1F : 0F;
            valves[i] += (target - valves[i]) * 0.6F;
        }
    }

    public float valve(int i, float partialTicks) {
        return valvesPrevious[i] + (valves[i] - valvesPrevious[i]) * partialTicks;
    }

    public int lowering() {
        return TrumpetPitch.valveLowering(valveDown[0], valveDown[1], valveDown[2]);
    }

    public double writtenPitch() {
        return bending ? TrumpetPitch.writtenPitch(meter, lowering()) : TrumpetPitch.snappedPitch(meter, lowering());
    }

    /** Sounding pitch: the trumpet is written a tone above it. */
    public double concertPitch() {
        return TrumpetPitch.toConcert(writtenPitch());
    }

    public void press(boolean v1, boolean v2, boolean v3) {
        valveDown[0] = v1;
        valveDown[1] = v2;
        valveDown[2] = v3;
    }
}
