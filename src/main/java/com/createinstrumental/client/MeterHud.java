package com.createinstrumental.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;

/**
 * Basic harmonic meter: a vertical brass bar on the right with a cursor showing
 * where the mouse sits. Partial markings and note names come in step 3.
 */
public final class MeterHud implements LayeredDraw.Layer {
    private static final int WIDTH = 10;
    private static final int HEIGHT = 120;
    private static final int FRAME = 0xFF602F24;
    private static final int FILL = 0xFF995A3D;
    private static final int CURSOR = 0xFFFFEB94;

    @Override
    public void render(GuiGraphics graphics, DeltaTracker delta) {
        if (!PlayingMode.isActive()) {
            return;
        }
        int x = graphics.guiWidth() - WIDTH - 16;
        int top = (graphics.guiHeight() - HEIGHT) / 2;
        graphics.fill(x - 1, top - 1, x + WIDTH + 1, top + HEIGHT + 1, FRAME);
        graphics.fill(x, top, x + WIDTH, top + HEIGHT, FILL);
        int cursorY = top + (int) Math.round((1.0 - PlayingMode.meter()) * (HEIGHT - 2));
        graphics.fill(x - 3, cursorY, x + WIDTH + 3, cursorY + 2, CURSOR);
    }
}
