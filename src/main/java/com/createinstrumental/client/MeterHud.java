package com.createinstrumental.client;

import com.createinstrumental.music.TrumpetPitch;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;

/**
 * Harmonic meter: a vertical brass bar on the right. Each partial is marked with a
 * tick and its note name (adjusted for the valves held down), and the cursor shows
 * where the mouse sits. The partial the cursor is in is highlighted.
 */
public final class MeterHud implements LayeredDraw.Layer {
    private static final int WIDTH = 10;
    private static final int HEIGHT = 168;
    private static final int FRAME = 0xFF602F24;
    private static final int FILL = 0xFF995A3D;
    private static final int BAND_HIGHLIGHT = 0xFFB57849;
    private static final int TICK = 0xFF592424;
    private static final int LABEL = 0xFFD7AA5E;
    private static final int LABEL_ACTIVE = 0xFFFFF9C7;
    private static final int CURSOR = 0xFFFFEB94;

    @Override
    public void render(GuiGraphics graphics, DeltaTracker delta) {
        if (!PlayingMode.isActive()) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        int x = graphics.guiWidth() - WIDTH - 16;
        int top = (graphics.guiHeight() - HEIGHT) / 2;
        int bottom = top + HEIGHT;
        graphics.fill(x - 1, top - 1, x + WIDTH + 1, bottom + 1, FRAME);
        graphics.fill(x, top, x + WIDTH, bottom, FILL);

        double meter = PlayingMode.meter();
        int current = TrumpetPitch.nearestPartial(meter);
        int lowering = TrumpetPitch.valveLowering(
                TrumpetValves.isPressed(0), TrumpetValves.isPressed(1), TrumpetValves.isPressed(2));

        // highlight the band the cursor is in
        double bandHeight = (double) HEIGHT / TrumpetPitch.PARTIAL_COUNT;
        int bandIndex = current - TrumpetPitch.LOWEST_PARTIAL;
        int bandBottom = bottom - (int) Math.round(bandIndex * bandHeight);
        int bandTop = bottom - (int) Math.round((bandIndex + 1) * bandHeight);
        graphics.fill(x, bandTop, x + WIDTH, bandBottom, BAND_HIGHLIGHT);

        for (int partial = TrumpetPitch.LOWEST_PARTIAL; partial <= TrumpetPitch.HIGHEST_PARTIAL; partial++) {
            int y = toScreenY(TrumpetPitch.meterPosition(partial), top);
            graphics.fill(x - 2, y, x + WIDTH + 2, y + 1, TICK);
            String name = TrumpetPitch.noteName(TrumpetPitch.openNote(partial) - lowering);
            int color = partial == current ? LABEL_ACTIVE : LABEL;
            graphics.drawString(font, name, x - 5 - font.width(name), y - 4, color, true);
        }

        int cursorY = toScreenY(meter, top);
        graphics.fill(x - 3, cursorY - 1, x + WIDTH + 3, cursorY + 1, CURSOR);
    }

    private static int toScreenY(double position, int top) {
        return top + (int) Math.round((1.0 - position) * HEIGHT);
    }
}
