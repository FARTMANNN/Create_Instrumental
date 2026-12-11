package com.createinstrumental.client;

import net.minecraft.util.Mth;

/**
 * Local player's valve state. Holds which valves are pressed and a smoothed
 * 0..1 press amount per valve for the renderer.
 *
 * <p>For now this only tracks the local player, so every trumpet on screen shows
 * the local valves. Per-player state gets synced when notes go multiplayer.
 */
public final class TrumpetValves {
    /** How far a valve cap travels when fully pressed, in model pixels. */
    public static final float TRAVEL_PIXELS = 0.5F;
    private static final float SPEED = 0.6F;

    private static final boolean[] PRESSED = new boolean[3];
    private static final float[] AMOUNT = new float[3];
    private static final float[] PREVIOUS = new float[3];

    public static void setPressed(int valve, boolean pressed) {
        PRESSED[valve] = pressed;
    }

    public static boolean isPressed(int valve) {
        return PRESSED[valve];
    }

    /** Called once per client tick. */
    public static void tick() {
        for (int i = 0; i < 3; i++) {
            PREVIOUS[i] = AMOUNT[i];
            float target = PRESSED[i] ? 1F : 0F;
            AMOUNT[i] += (target - AMOUNT[i]) * SPEED;
            if (Math.abs(target - AMOUNT[i]) < 0.01F) {
                AMOUNT[i] = target;
            }
        }
    }

    public static float amount(int valve, float partialTick) {
        return Mth.lerp(partialTick, PREVIOUS[valve], AMOUNT[valve]);
    }

    private TrumpetValves() {}
}
