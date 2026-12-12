package com.createinstrumental.client.ponder;

import com.createinstrumental.music.TrumpetPitch;
import com.createinstrumental.registry.ModItems;
import java.util.function.Consumer;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class TrumpetScenes {

    /**
     * A player (wearing the viewer's skin) demonstrates Playing Mode with the real HUD on
     * screen: blowing, climbing the harmonics, every valve combination, bending, dynamics.
     */
    public static void playing(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("trumpet_playing", "Playing the Trumpet");
        // A single block as a stage, zoomed so the whole player and the bell fit in view.
        scene.configureBasePlate(2, 2, 1);
        scene.scaleSceneView(2.1F);
        scene.showBasePlate();
        scene.idle(10);

        // Fresh performer, HUD and script state every time the scene (re)starts.
        TrumpetPerformance[] perf = new TrumpetPerformance[1];
        PlayingHudElement[] hud = new PlayingHudElement[1];
        Vec3 feet = new Vec3(2.5, 1, 2.5);
        // Ponder's default camera (SceneTransform: rotX -35, rotY 145) looks from the
        // direction a player facing yaw 145 would face. Yaw 55 shows their right side in
        // profile; 70 turns them 15 degrees toward the camera so the face and both hands show.
        // The bell points to the right of the screen, valves on top.
        float yaw = 70F;
        Vec3 forward = new Vec3(-Math.sin(Math.toRadians(yaw)), 0, Math.cos(Math.toRadians(yaw)));
        scene.addInstruction(ps -> {
            perf[0] = new TrumpetPerformance();
            TrumpeterElement player = new TrumpeterElement(feet, yaw, perf[0]);
            player.setVisible(true);
            player.forceApplyFade(1F);
            ps.addElement(player);
            hud[0] = new PlayingHudElement(perf[0]);
            hud[0].setVisible(false);
            ps.addElement(hud[0]);
        });
        Consumer<Consumer<TrumpetPerformance>> act = change -> scene.addInstruction(ps -> change.accept(perf[0]));
        Vec3 head = feet.add(0, 2, 0);
        Vec3 bell = feet.add(0, 1.5, 0).add(forward.scale(1.3));
        ItemStack trumpet = new ItemStack(ModItems.TRUMPET.get());
        scene.idle(15);

        // ---- entering ----
        scene.overlay().showControls(head.add(0, 0.4, 0), Pointing.DOWN, 50).rightClick().whileSneaking()
                .withItem(trumpet);
        scene.overlay().showText(60).text("Hold a Trumpet and Sneak + Right-Click to enter Playing Mode")
                .pointAt(head).placeNearTarget().attachKeyFrame();
        scene.idle(65);
        scene.addInstruction(ps -> {
            hud[0].setVisible(true);
            hud[0].setFade(1F);
        });
        scene.overlay().showText(80)
                .text("The Playing Mode panel shows your note, the harmonic meter and the valves")
                .pointAt(head).placeNearTarget();
        scene.idle(90);

        // ---- blowing ----
        scene.overlay().showControls(head.add(0, 0.4, 0), Pointing.DOWN, 40).leftClick();
        act.accept(p -> p.blowing = true);
        scene.overlay().showText(60).text("Hold Left-Click to blow")
                .pointAt(bell).placeNearTarget().attachKeyFrame();
        scene.idle(70);

        // ---- harmonics ----
        scene.overlay().showText(110)
                .text("Move the mouse up and down to climb the harmonics. The pitch snaps to each one")
                .pointAt(head).placeNearTarget().attachKeyFrame();
        for (int partial = 2; partial <= 8; partial++) {
            int target = partial;
            act.accept(p -> p.meterTarget = TrumpetPitch.meterPosition(target));
            scene.idle(14);
        }
        for (int partial = 7; partial >= 3; partial--) {
            int target = partial;
            act.accept(p -> p.meterTarget = TrumpetPitch.meterPosition(target));
            scene.idle(8);
        }
        act.accept(p -> p.meterTarget = TrumpetPitch.meterPosition(4));
        scene.idle(15);

        // ---- valves: a chromatic walk down from C5 using every combination ----
        scene.overlay().showText(150)
                .text("The valve keys lower the note: valve 1 by two semitones, valve 2 by one, valve 3 by three")
                .pointAt(bell).placeNearTarget().attachKeyFrame();
        boolean[][] fingerings = {
                {false, true, false}, {true, false, false}, {true, true, false}, {false, true, true},
                {true, false, true}, {true, true, true}, {false, false, false}};
        for (boolean[] f : fingerings) {
            act.accept(p -> p.press(f[0], f[1], f[2]));
            scene.idle(18);
        }
        scene.idle(10);

        // ---- bending ----
        act.accept(p -> p.bending = true);
        scene.overlay().showText(90).text("Hold Sneak to bend smoothly between harmonics")
                .pointAt(head).placeNearTarget().attachKeyFrame();
        act.accept(p -> p.meterTarget = TrumpetPitch.meterPosition(5));
        scene.idle(30);
        act.accept(p -> p.meterTarget = TrumpetPitch.meterPosition(3) + 0.03);
        scene.idle(35);
        act.accept(p -> p.meterTarget = TrumpetPitch.meterPosition(4));
        scene.idle(30);
        act.accept(p -> p.bending = false);

        // ---- dynamics ----
        scene.overlay().showControls(head.add(0, 0.4, 0), Pointing.DOWN, 60).scroll();
        scene.overlay().showText(80).text("Scroll to play softer or louder, from pp up to ff")
                .pointAt(bell).placeNearTarget().attachKeyFrame();
        for (int d = 0; d <= 5; d++) {
            int dyn = d;
            act.accept(p -> p.dynamic = dyn);
            scene.idle(14);
        }
        act.accept(p -> p.dynamic = 3);
        scene.idle(10);

        // ---- stopping ----
        act.accept(p -> p.blowing = false);
        scene.overlay().showText(70).text("Sneak + Right-Click again, or press Esc, to stop playing")
                .pointAt(head).placeNearTarget().attachKeyFrame();
        scene.idle(40);
        scene.addInstruction(ps -> hud[0].setVisible(false));
        scene.idle(40);
        scene.markAsFinished();
    }

    private TrumpetScenes() {}
}
