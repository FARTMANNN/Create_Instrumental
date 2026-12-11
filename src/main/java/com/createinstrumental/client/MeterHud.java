package com.createinstrumental.client;

import com.createinstrumental.music.TrumpetPitch;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;

/**
 * Playing Mode HUD, on the right of the screen:
 * <ul>
 *   <li>note readout: the note you're on and how many cents sharp or flat, lit while blowing</li>
 *   <li>harmonic meter: a tick and note name per partial, the cursor's band highlighted</li>
 *   <li>valve buttons 1 2 3 with their keys, pressed down while held</li>
 * </ul>
 * Drawn with plain fills in Create's brass palette; it can move to a texture later.
 */
public final class MeterHud implements LayeredDraw.Layer {
    private static final int BAR_W = 10;
    private static final int BAR_H = 150;
    private static final int PANEL_W = 64;

    private static final int PANEL = 0xC01E120C;
    private static final int RIM = 0xFF995A3D;
    private static final int RIM_LIGHT = 0xFFD7AA5E;
    private static final int BAR = 0xFF602F24;
    private static final int BAND = 0xFF9E6947;
    private static final int TICK = 0xFFE4B763;
    private static final int LABEL = 0xFFB57849;
    private static final int LABEL_ACTIVE = 0xFFFFF9C7;
    private static final int CURSOR = 0xFFFFEB94;
    private static final int IN_TUNE = 0xFFFBDC7D;
    private static final int OFF_TUNE = 0xFF9E6947;
    private static final int VALVE_UP = 0xFFBF8E55;
    private static final int VALVE_DOWN = 0xFF724731;

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        if (!PlayingMode.isActive()) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        int right = g.guiWidth() - 8;
        int left = right - PANEL_W;
        int barX = right - BAR_W - 10;
        int barTop = (g.guiHeight() - BAR_H) / 2 + 6;
        int barBottom = barTop + BAR_H;
        int panelTop = barTop - 34;
        int panelBottom = barBottom + 36;

        panel(g, left, panelTop, right, panelBottom);

        // ---- note readout ----
        double written = PlayingMode.writtenPitch();
        int nearest = (int) Math.round(written);
        int cents = (int) Math.round((written - nearest) * 100);
        boolean blowing = PlayingMode.isBlowing();
        boolean inTune = Math.abs(cents) <= 10;
        String note = TrumpetPitch.noteName(nearest);
        g.pose().pushPose();
        g.pose().translate(left + PANEL_W / 2F, panelTop + 6, 0);
        g.pose().scale(2F, 2F, 1F);
        g.drawString(font, note, -font.width(note) / 2, 0, blowing ? LABEL_ACTIVE : LABEL, true);
        g.pose().popPose();
        String tune = PlayingMode.isBending()
                ? "bend " + (cents > 0 ? "+" : "") + cents + "c"
                : inTune ? "in tune" : (cents > 0 ? "+" : "") + cents + "c";
        g.drawString(font, tune, left + (PANEL_W - font.width(tune)) / 2, panelTop + 24,
                inTune ? IN_TUNE : OFF_TUNE, false);

        // ---- harmonic meter ----
        g.fill(barX - 1, barTop - 1, barX + BAR_W + 1, barBottom + 1, RIM);
        g.fill(barX, barTop, barX + BAR_W, barBottom, BAR);
        double meter = PlayingMode.meter();
        int current = TrumpetPitch.nearestPartial(meter);
        int lowering = TrumpetPitch.valveLowering(
                TrumpetValves.isPressed(0), TrumpetValves.isPressed(1), TrumpetValves.isPressed(2));
        double band = (double) BAR_H / TrumpetPitch.PARTIAL_COUNT;
        int bandIndex = current - TrumpetPitch.LOWEST_PARTIAL;
        g.fill(barX, barBottom - (int) Math.round((bandIndex + 1) * band),
                barX + BAR_W, barBottom - (int) Math.round(bandIndex * band), BAND);
        for (int partial = TrumpetPitch.LOWEST_PARTIAL; partial <= TrumpetPitch.HIGHEST_PARTIAL; partial++) {
            int y = toY(TrumpetPitch.meterPosition(partial), barTop);
            g.fill(barX - 3, y, barX + BAR_W + 3, y + 1, TICK);
            String name = TrumpetPitch.noteName(TrumpetPitch.openNote(partial) - lowering);
            g.drawString(font, name, barX - 6 - font.width(name), y - 4,
                    partial == current ? LABEL_ACTIVE : LABEL, false);
        }
        int cursorY = toY(meter, barTop);
        g.fill(barX - 5, cursorY - 1, barX + BAR_W + 5, cursorY + 1, CURSOR);

        // ---- valves ----
        int valveY = barBottom + 8;
        int spacing = 18;
        int firstX = left + (PANEL_W - spacing * 2) / 2;
        for (int i = 0; i < 3; i++) {
            int cx = firstX + i * spacing;
            float press = TrumpetValves.amount(i, delta.getGameTimeDeltaPartialTick(false));
            int drop = Math.round(press * 2);
            g.fill(cx - 6, valveY + 2, cx + 6, valveY + 12, RIM);
            g.fill(cx - 5, valveY + drop, cx + 5, valveY + 9 + drop, press > 0.5F ? VALVE_DOWN : VALVE_UP);
            g.fill(cx - 5, valveY + drop, cx + 5, valveY + 1 + drop, RIM_LIGHT);
            Component key = ClientSetup.VALVE_KEYS[i].getTranslatedKeyMessage();
            g.drawString(font, key, cx - font.width(key) / 2, valveY + 15, LABEL, false);
        }
    }

    private static void panel(GuiGraphics g, int x0, int y0, int x1, int y1) {
        g.fill(x0 + 1, y0, x1 - 1, y1, PANEL);
        g.fill(x0, y0 + 1, x1, y1 - 1, PANEL);
        g.fill(x0 + 1, y0, x1 - 1, y0 + 1, RIM_LIGHT);
        g.fill(x0 + 1, y1 - 1, x1 - 1, y1, RIM);
        g.fill(x0, y0 + 1, x0 + 1, y1 - 1, RIM);
        g.fill(x1 - 1, y0 + 1, x1, y1 - 1, RIM);
    }

    private static int toY(double position, int top) {
        return top + (int) Math.round((1.0 - position) * BAR_H);
    }
}
