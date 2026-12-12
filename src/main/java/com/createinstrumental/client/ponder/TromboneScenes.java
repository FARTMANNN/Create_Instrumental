package com.createinstrumental.client.ponder;

import com.createinstrumental.music.TrumpetPitch;
import com.createinstrumental.registry.ModItems;
import java.util.function.Consumer;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class TromboneScenes {

    /**
     * The trombone's Playing Mode: the same harmonics on the mouse's up/down, the slide on
     * left/right (seven positions, a semitone each), and Sneak for a glissando.
     */
    public static void playing(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("trombone_playing", "Playing the Trombone");
        scene.configureBasePlate(2, 2, 1);
        scene.scaleSceneView(1.8F);
        scene.showBasePlate();
        scene.idle(10);

        TrombonePerformance[] perf = new TrombonePerformance[1];
        PlayingHudElement[] hud = new PlayingHudElement[1];
        Vec3 feet = new Vec3(2.5, 1, 2.5);
        // Same angle as the trumpet scene: right side towards the camera, bell to the right.
        float yaw = 70F;
        Vec3 forward = new Vec3(-Math.sin(Math.toRadians(yaw)), 0, Math.cos(Math.toRadians(yaw)));
        scene.addInstruction(ps -> {
            perf[0] = new TrombonePerformance();
            TrumpeterElement player = new TrumpeterElement(feet, yaw, perf[0]);
            player.setVisible(true);
            player.forceApplyFade(1F);
            ps.addElement(player);
            hud[0] = new PlayingHudElement(perf[0]);
            hud[0].setVisible(false);
            ps.addElement(hud[0]);
        });
        Consumer<Consumer<TrombonePerformance>> act = change -> scene.addInstruction(ps -> change.accept(perf[0]));
        Vec3 head = feet.add(0, 2, 0);
        Vec3 bell = feet.add(0, 1.45, 0).add(forward.scale(1.5));
        Vec3 slideEnd = feet.add(0, 1.35, 0).add(forward.scale(2.0));
        ItemStack trombone = new ItemStack(ModItems.TROMBONE.get());
        scene.idle(15);

        // ---- entering ----
        scene.overlay().showControls(head.add(0, 0.4, 0), Pointing.DOWN, 50).rightClick().whileSneaking()
                .withItem(trombone);
        scene.overlay().showText(60).text("Hold a Trombone and Sneak + Right-Click to enter Playing Mode")
                .pointAt(head).placeNearTarget().attachKeyFrame();
        scene.idle(65);
        scene.addInstruction(ps -> {
            hud[0].setVisible(true);
            hud[0].setFade(1F);
        });
        act.accept(p -> p.blowing = true);
        scene.overlay().showControls(head.add(0, 0.4, 0), Pointing.DOWN, 40).leftClick();
        scene.overlay().showText(70).text("Hold Left-Click to blow. Mouse up and down picks the harmonic, as on the trumpet")
                .pointAt(bell).placeNearTarget().attachKeyFrame();
        for (int partial = 2; partial <= 6; partial++) {
            int target = partial;
            act.accept(p -> p.meterTarget = TrumpetPitch.meterPosition(target));
            scene.idle(14);
        }
        act.accept(p -> p.meterTarget = TrumpetPitch.meterPosition(4));
        scene.idle(20);

        // ---- slide positions: a chromatic walk down from F4 ----
        scene.overlay().showText(140)
                .text("Instead of valves, move the mouse left and right to work the slide. Each of its seven positions lowers the note a semitone")
                .pointAt(slideEnd).placeNearTarget().attachKeyFrame();
        for (int pos = 1; pos <= 7; pos++) {
            int target = pos;
            act.accept(p -> p.slideTarget = target);
            scene.idle(18);
        }
        for (int pos = 6; pos >= 1; pos -= 2) {
            int target = pos;
            act.accept(p -> p.slideTarget = target);
            scene.idle(10);
        }
        act.accept(p -> p.slideTarget = 1);
        scene.idle(15);

        // ---- glissando ----
        act.accept(p -> p.bending = true);
        scene.overlay().showText(100).text("Hold Sneak and the slide stops snapping: glide between notes for the classic trombone smear")
                .pointAt(slideEnd).placeNearTarget().attachKeyFrame();
        act.accept(p -> p.slideTarget = 7);
        scene.idle(35);
        act.accept(p -> p.slideTarget = 1);
        scene.idle(35);
        act.accept(p -> {
            p.meterTarget = TrumpetPitch.meterPosition(5);
            p.slideTarget = 4.5;
        });
        scene.idle(25);
        act.accept(p -> p.slideTarget = 1);
        scene.idle(25);
        act.accept(p -> p.bending = false);

        // ---- dynamics + stop ----
        scene.overlay().showControls(head.add(0, 0.4, 0), Pointing.DOWN, 50).scroll();
        scene.overlay().showText(70).text("Scroll for softer or louder")
                .pointAt(bell).placeNearTarget().attachKeyFrame();
        for (int d = 1; d <= 5; d++) {
            int dyn = d;
            act.accept(p -> p.dynamic = dyn);
            scene.idle(12);
        }
        act.accept(p -> {
            p.dynamic = 3;
            p.blowing = false;
        });
        scene.overlay().showText(60).text("Sneak + Right-Click again, or press Esc, to stop playing")
                .pointAt(head).placeNearTarget();
        scene.idle(40);
        scene.addInstruction(ps -> hud[0].setVisible(false));
        scene.idle(30);
        scene.markAsFinished();
    }

    private TromboneScenes() {}
}
