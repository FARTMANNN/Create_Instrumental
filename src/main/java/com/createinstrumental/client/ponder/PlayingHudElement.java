package com.createinstrumental.client.ponder;

import com.createinstrumental.client.PlayingMode;
import com.createinstrumental.music.TrombonePitch;
import com.createinstrumental.music.TrumpetPitch;
import com.mojang.blaze3d.systems.RenderSystem;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedOverlayElementBase;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Ponder-only panel: shows what the player is *doing* rather than copying the game HUD.
 * A compact harmonic meter and note readout, plus the inputs lighting up as they're
 * used: the mouse (left button, up/down, scroll), the three valve keys and Sneak.
 */
public class PlayingHudElement extends AnimatedOverlayElementBase {
    private static final int PANEL = 0xE01E120C;
    private static final int RIM = 0xFF995A3D;
    private static final int RIM_LIGHT = 0xFFD7AA5E;
    private static final int DIM = 0xFF5A3A28;
    private static final int KEY = 0xFF3A2418;
    private static final int LIT = 0xFFFBCC68;
    private static final int TEXT = 0xFFD7AA5E;
    private static final int TEXT_LIT = 0xFFFFF9C7;
    private static final int BAR = 0xFF602F24;
    private static final int BAND = 0xFF9E6947;
    private static final int CURSOR = 0xFFFFEB94;

    private final TrumpetPerformance perf;

    public PlayingHudElement(TrumpetPerformance performance) {
        this.perf = performance;
    }

    @Override
    public void render(PonderScene scene, PonderUI screen, GuiGraphics g, float partialTicks, float fade) {
        // Visibility alone decides whether the panel shows; Ponder's fade value is not
        // driven for custom overlays and made the panel blink on and off between frames.
        Font font = Minecraft.getInstance().font;
        int w = 112;
        int h = 132;
        // Left side: Ponder's text boxes appear to the right of what they point at.
        int x0 = 14;
        // Drawn at 80% so it clears Ponder's title box above and the buttons below.
        float scale = 0.8F;
        int y0 = Math.round(screen.height / 2F - h * scale / 2F + 4);

        g.flush();
        RenderSystem.disableDepthTest();
        g.pose().pushPose();
        g.pose().translate(0, 0, 600);
        g.pose().translate(x0, y0, 0);
        g.pose().scale(scale, scale, 1F);
        g.pose().translate(-x0, -y0, 0);

        frame(g, x0, y0, x0 + w, y0 + h);

        // ---- note readout ----
        double written = perf.writtenPitch();
        int nearest = (int) Math.round(written);
        int cents = (int) Math.round((written - nearest) * 100);
        String note = TrumpetPitch.noteName(nearest);
        g.pose().pushPose();
        g.pose().translate(x0 + 30, y0 + 8, 0);
        g.pose().scale(2F, 2F, 1F);
        g.drawString(font, note, -font.width(note) / 2, 0, perf.blowing ? TEXT_LIT : TEXT, false);
        g.pose().popPose();
        String sub = perf.bending ? "bend " + (cents > 0 ? "+" : "") + cents + "c"
                : PlayingMode.DYNAMIC_NAMES[perf.dynamic];
        g.drawString(font, sub, x0 + 30 - font.width(sub) / 2, y0 + 28, TEXT, false);

        // ---- compact meter ----
        int barX = x0 + w - 18;
        int barTop = y0 + 8;
        int barH = h - 16;
        int barBottom = barTop + barH;
        g.fill(barX - 1, barTop - 1, barX + 9, barBottom + 1, RIM);
        g.fill(barX, barTop, barX + 8, barBottom, BAR);
        int current = TrumpetPitch.nearestPartial(perf.meter);
        double band = (double) barH / TrumpetPitch.PARTIAL_COUNT;
        int bi = current - TrumpetPitch.LOWEST_PARTIAL;
        g.fill(barX, barBottom - (int) Math.round((bi + 1) * band), barX + 8,
                barBottom - (int) Math.round(bi * band), BAND);
        for (int p = TrumpetPitch.LOWEST_PARTIAL; p <= TrumpetPitch.HIGHEST_PARTIAL; p++) {
            int y = barTop + (int) Math.round((1 - TrumpetPitch.meterPosition(p)) * barH);
            g.fill(barX - 2, y, barX + 10, y + 1, RIM_LIGHT);
            int open = perf instanceof TrombonePerformance ? TrombonePitch.openNote(p) : TrumpetPitch.openNote(p);
            String name = TrumpetPitch.noteName(open - perf.lowering());
            g.drawString(font, name, barX - 4 - font.width(name), y - 4, p == current ? TEXT_LIT : DIM, false);
        }
        int cy = barTop + (int) Math.round((1 - perf.meter) * barH);
        g.fill(barX - 4, cy - 1, barX + 12, cy + 1, CURSOR);

        // ---- mouse ----
        int mx = x0 + 10;
        int my = y0 + 44;
        g.fill(mx, my, mx + 18, my + 26, RIM);
        g.fill(mx + 1, my + 1, mx + 17, my + 25, KEY);
        g.fill(mx + 1, my + 1, mx + 8, my + 10, perf.blowing ? LIT : DIM);   // left button
        g.fill(mx + 10, my + 1, mx + 17, my + 10, DIM);                       // right button
        boolean wheel = perf.scrolledAgo < 10;
        g.fill(mx + 8, my + 2, mx + 10, my + 8, wheel ? LIT : RIM_LIGHT);     // wheel
        boolean moving = perf.meterMovedAgo < 10;
        arrow(g, mx + 26, my + 6, true, moving && perf.meterDirection > 0);
        arrow(g, mx + 26, my + 16, false, moving && perf.meterDirection < 0);

        int ky = y0 + h - 44;
        if (perf instanceof TrombonePerformance tb) {
            // ---- mouse left/right + the slide ----
            boolean sliding = tb.slideMovedAgo < 12;
            sideArrow(g, mx + 2, my + 32, true, sliding && tb.slideDirection < 0);
            sideArrow(g, mx + 16, my + 32, false, sliding && tb.slideDirection > 0);
            int rx0 = x0 + 10;
            int rx1 = x0 + 64;
            g.fill(rx0 - 1, ky + 4, rx1 + 1, ky + 9, RIM);
            g.fill(rx0, ky + 5, rx1, ky + 8, BAR);
            double pos = tb.slide(partialTicks);
            int near = (int) Math.round(pos);
            for (int p = 1; p <= TrombonePitch.POSITIONS; p++) {
                int px = rx0 + (rx1 - rx0) * (p - 1) / (TrombonePitch.POSITIONS - 1);
                g.fill(px, ky + 2, px + 1, ky + 11, p == near ? TEXT_LIT : RIM_LIGHT);
            }
            int cx = rx0 + (int) Math.round((rx1 - rx0) * (pos - 1) / (TrombonePitch.POSITIONS - 1));
            g.fill(rx0, ky + 5, cx, ky + 8, BAND);
            g.fill(cx - 2, ky, cx + 3, ky + 13, CURSOR);
            String lab = perf.bending ? "glide" : "slide pos " + near;
            g.drawString(font, lab, rx0, ky + 17, DIM, false);
            key(g, font, x0 + 10, ky + 30, 51, "Sneak", perf.bending);
            g.pose().popPose();
            g.flush();
            RenderSystem.enableDepthTest();
            return;
        }

        // ---- valve keys + sneak ----
        String[] labels = {"J", "K", "L"};
        for (int i = 0; i < 3; i++) {
            int kx = x0 + 10 + i * 18;
            float press = perf.valve(i, partialTicks);
            key(g, font, kx, ky + Math.round(press * 2), 15, labels[i], press > 0.5F);
            String v = String.valueOf(i + 1);
            g.drawString(font, v, kx + 8 - font.width(v) / 2, ky + 19, DIM, false);
        }
        key(g, font, x0 + 10, ky + 30, 51, "Sneak", perf.bending);

        g.pose().popPose();
        g.flush();
        RenderSystem.enableDepthTest();
    }

    private static void key(GuiGraphics g, Font font, int x, int y, int width, String label, boolean lit) {
        g.fill(x, y, x + width, y + 14, RIM);
        g.fill(x + 1, y + 1, x + width - 1, y + 13, lit ? LIT : KEY);
        g.drawString(font, label, x + (width - font.width(label)) / 2, y + 3, lit ? 0xFF3A2418 : TEXT, false);
    }

    private static void arrow(GuiGraphics g, int x, int y, boolean up, boolean lit) {
        int c = lit ? LIT : DIM;
        for (int row = 0; row < 4; row++) {
            int yy = up ? y + row : y + 3 - row;
            g.fill(x - row, yy, x + row + 1, yy + 1, c);
        }
    }

    private static void sideArrow(GuiGraphics g, int x, int y, boolean left, boolean lit) {
        int c = lit ? LIT : DIM;
        for (int col = 0; col < 4; col++) {
            int xx = left ? x + col : x + 3 - col;
            g.fill(xx, y - col, xx + 1, y + col + 1, c);
        }
    }

    private static void frame(GuiGraphics g, int x0, int y0, int x1, int y1) {
        g.fill(x0 + 1, y0, x1 - 1, y1, PANEL);
        g.fill(x0, y0 + 1, x1, y1 - 1, PANEL);
        g.fill(x0 + 1, y0, x1 - 1, y0 + 1, RIM_LIGHT);
        g.fill(x0 + 1, y1 - 1, x1 - 1, y1, RIM);
        g.fill(x0, y0 + 1, x0 + 1, y1 - 1, RIM);
        g.fill(x1 - 1, y0 + 1, x1, y1 - 1, RIM);
    }
}
