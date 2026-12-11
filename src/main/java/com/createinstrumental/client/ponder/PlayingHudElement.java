package com.createinstrumental.client.ponder;

import com.createinstrumental.client.ClientSetup;
import com.createinstrumental.client.MeterHud;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedOverlayElementBase;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The real Playing Mode panel, drawn on the Ponder screen and driven by the scene's script. */
public class PlayingHudElement extends AnimatedOverlayElementBase {
    private final TrumpetPerformance performance;

    public PlayingHudElement(TrumpetPerformance performance) {
        this.performance = performance;
    }

    @Override
    public void render(PonderScene scene, PonderUI screen, GuiGraphics graphics, float partialTicks, float fade) {
        if (fade < 0.05F) {
            return;
        }
        float[] valves = new float[3];
        Component[] keys = new Component[3];
        for (int i = 0; i < 3; i++) {
            valves[i] = performance.valve(i, partialTicks);
            keys[i] = ClientSetup.VALVE_KEYS[i].getTranslatedKeyMessage();
        }
        var state = new MeterHud.State(performance.meter, performance.writtenPitch(), performance.blowing,
                performance.bending, performance.dynamic, valves, keys);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 400);
        MeterHud.draw(graphics, screen.width - 24, screen.height / 2 - 10, state, fade);
        graphics.pose().popPose();
    }
}
