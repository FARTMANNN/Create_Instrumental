package com.createinstrumental.client;

import com.createinstrumental.music.Instrument;
import com.createinstrumental.music.TrombonePitch;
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
 *   <li>note readout: the note you're on, tuning or bend in cents, and the dynamic (pp..ff)</li>
 *   <li>harmonic meter: a tick and note name per partial, the cursor's band highlighted</li>
 *   <li>trumpet: valve buttons 1 2 3 with their keys, pressed down while held</li>
 *   <li>trombone: the slide, with its seven positions</li>
 * </ul>
 * {@link #draw} is shared with the Ponder scene, which feeds it a scripted {@link State}.
 */
public final class MeterHud implements LayeredDraw.Layer {
    private static final int BAR_W = 10;
    private static final int BAR_H = 150;
    public static final int PANEL_W = 64;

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

    /** Everything the HUD shows. */
    public record State(double meter, double writtenPitch, boolean blowing, boolean bending, int dynamic,
                        float[] valves, Component[] keys, Instrument instrument, double slidePosition) {}

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        if (!PlayingMode.isActive()) {
            return;
        }
        float pt = delta.getGameTimeDeltaPartialTick(false);
        float[] valves = new float[3];
        Component[] keys = new Component[3];
        for (int i = 0; i < 3; i++) {
            valves[i] = TrumpetValves.amount(i, pt);
            keys[i] = ClientSetup.VALVE_KEYS[i].getTranslatedKeyMessage();
        }
        State state = new State(PlayingMode.meter(), PlayingMode.writtenPitch(), PlayingMode.isBlowing(),
                PlayingMode.isBending(), PlayingMode.dynamic(), valves, keys, PlayingMode.instrument(),
                PlayingMode.slidePosition());
        draw(g, g.guiWidth() - 8, g.guiHeight() / 2, state, 1F);
    }

    /** Draws the panel with its right edge at {@code right}, vertically centred on {@code centerY}. */
    public static void draw(GuiGraphics g, int right, int centerY, State s, float alpha) {
        Font font = Minecraft.getInstance().font;
        int left = right - PANEL_W;
        int barX = right - BAR_W - 10;
        int barTop = centerY - BAR_H / 2 + 6;
        int barBottom = barTop + BAR_H;
        int panelTop = barTop - 40;
        int panelBottom = barBottom + 36;

        panel(g, left, panelTop, right, panelBottom, alpha);

        // ---- note readout ----
        int nearest = (int) Math.round(s.writtenPitch());
        int cents = (int) Math.round((s.writtenPitch() - nearest) * 100);
        boolean inTune = Math.abs(cents) <= 10;
        String note = TrumpetPitch.noteName(nearest);
        g.pose().pushPose();
        g.pose().translate(left + PANEL_W / 2F, panelTop + 6, 0);
        g.pose().scale(2F, 2F, 1F);
        g.drawString(font, note, -font.width(note) / 2, 0, a(s.blowing() ? LABEL_ACTIVE : LABEL, alpha), true);
        g.pose().popPose();
        String tune = s.bending()
                ? "bend " + (cents > 0 ? "+" : "") + cents + "c"
                : inTune ? "in tune" : (cents > 0 ? "+" : "") + cents + "c";
        g.drawString(font, tune, left + (PANEL_W - font.width(tune)) / 2, panelTop + 24,
                a(inTune && !s.bending() ? IN_TUNE : OFF_TUNE, alpha), false);
        String dyn = PlayingMode.DYNAMIC_NAMES[s.dynamic()];
        g.drawString(font, dyn, left + (PANEL_W - font.width(dyn)) / 2, panelTop + 33, a(LABEL, alpha), false);

        // ---- harmonic meter ----
        g.fill(barX - 1, barTop - 1, barX + BAR_W + 1, barBottom + 1, a(RIM, alpha));
        g.fill(barX, barTop, barX + BAR_W, barBottom, a(BAR, alpha));
        int current = TrumpetPitch.nearestPartial(s.meter());
        boolean trombone = s.instrument() == Instrument.TROMBONE;
        int lowering = trombone ? (int) Math.round(s.slidePosition() - 1)
                : TrumpetPitch.valveLowering(s.valves()[0] > 0.5F, s.valves()[1] > 0.5F, s.valves()[2] > 0.5F);
        double band = (double) BAR_H / TrumpetPitch.PARTIAL_COUNT;
        int bandIndex = current - TrumpetPitch.LOWEST_PARTIAL;
        g.fill(barX, barBottom - (int) Math.round((bandIndex + 1) * band),
                barX + BAR_W, barBottom - (int) Math.round(bandIndex * band), a(BAND, alpha));
        for (int partial = TrumpetPitch.LOWEST_PARTIAL; partial <= TrumpetPitch.HIGHEST_PARTIAL; partial++) {
            int y = toY(TrumpetPitch.meterPosition(partial), barTop);
            g.fill(barX - 3, y, barX + BAR_W + 3, y + 1, a(TICK, alpha));
            int open = trombone ? TrombonePitch.openNote(partial) : TrumpetPitch.openNote(partial);
            String name = TrumpetPitch.noteName(open - lowering);
            g.drawString(font, name, barX - 6 - font.width(name), y - 4,
                    a(partial == current ? LABEL_ACTIVE : LABEL, alpha), false);
        }
        int cursorY = toY(s.meter(), barTop);
        g.fill(barX - 5, cursorY - 1, barX + BAR_W + 5, cursorY + 1, a(CURSOR, alpha));

        if (trombone) {
            drawSlide(g, font, left, barBottom + 8, s.slidePosition(), s.bending(), alpha);
            return;
        }

        // ---- valves ----
        int valveY = barBottom + 8;
        int spacing = 18;
        int firstX = left + (PANEL_W - spacing * 2) / 2;
        for (int i = 0; i < 3; i++) {
            int cx = firstX + i * spacing;
            float press = s.valves()[i];
            int drop = Math.round(press * 2);
            g.fill(cx - 6, valveY + 2, cx + 6, valveY + 12, a(RIM, alpha));
            g.fill(cx - 5, valveY + drop, cx + 5, valveY + 9 + drop, a(press > 0.5F ? VALVE_DOWN : VALVE_UP, alpha));
            g.fill(cx - 5, valveY + drop, cx + 5, valveY + 1 + drop, a(RIM_LIGHT, alpha));
            Component key = s.keys()[i];
            g.drawString(font, key, cx - font.width(key) / 2, valveY + 15, a(LABEL, alpha), false);
        }
    }

    /** The slide: a rail with the seven positions, the slide's end marking where it is. */
    private static void drawSlide(GuiGraphics g, Font font, int left, int y, double position, boolean gliding,
                                  float alpha) {
        int x0 = left + 6;
        int x1 = left + PANEL_W - 6;
        g.fill(x0 - 1, y + 3, x1 + 1, y + 7, a(RIM, alpha));
        g.fill(x0, y + 4, x1, y + 6, a(BAR, alpha));
        int nearest = (int) Math.round(position);
        for (int p = 1; p <= TrombonePitch.POSITIONS; p++) {
            int px = x0 + (x1 - x0) * (p - 1) / (TrombonePitch.POSITIONS - 1);
            g.fill(px, y + 1, px + 1, y + 9, a(p == nearest ? LABEL_ACTIVE : TICK, alpha));
        }
        int cx = x0 + (int) Math.round((x1 - x0) * (position - 1) / (TrombonePitch.POSITIONS - 1));
        g.fill(x0, y + 4, cx, y + 6, a(VALVE_UP, alpha));
        g.fill(cx - 2, y, cx + 3, y + 10, a(CURSOR, alpha));
        String label = gliding ? "glide" : "pos " + nearest;
        g.drawString(font, label, left + (PANEL_W - font.width(label)) / 2, y + 14, a(LABEL, alpha), false);
    }

    private static int a(int argb, float alpha) {
        int base = (argb >>> 24) & 0xFF;
        int out = Math.max(4, Math.round(base * alpha));
        return (out << 24) | (argb & 0xFFFFFF);
    }

    private static void panel(GuiGraphics g, int x0, int y0, int x1, int y1, float alpha) {
        g.fill(x0 + 1, y0, x1 - 1, y1, a(PANEL, alpha));
        g.fill(x0, y0 + 1, x1, y1 - 1, a(PANEL, alpha));
        g.fill(x0 + 1, y0, x1 - 1, y0 + 1, a(RIM_LIGHT, alpha));
        g.fill(x0 + 1, y1 - 1, x1 - 1, y1, a(RIM, alpha));
        g.fill(x0, y0 + 1, x0 + 1, y1 - 1, a(RIM, alpha));
        g.fill(x1 - 1, y0 + 1, x1, y1 - 1, a(RIM, alpha));
    }

    private static int toY(double position, int top) {
        return top + (int) Math.round((1.0 - position) * BAR_H);
    }
}
