package com.createinstrumental.client.ponder;

import com.createinstrumental.registry.ModItems;
import com.createinstrumental.registry.ModParticles;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class TrumpetScenes {

    /** How to play: entering Playing Mode, blowing, the meter, valves, bending and stopping. */
    public static void playing(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("trumpet_playing", "Playing the Trumpet");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        ItemStack trumpet = new ItemStack(ModItems.TRUMPET.get());
        Vec3 spot = util.vector().topOf(2, 0, 2);
        scene.world().createItemEntity(spot.add(0, 0.5, 0), Vec3.ZERO, trumpet);
        scene.idle(15);

        scene.overlay().showText(70).text("Trumpets are played from Playing Mode")
                .pointAt(spot).placeNearTarget().attachKeyFrame();
        scene.idle(80);

        scene.overlay().showControls(spot.add(0, 1, 0), Pointing.DOWN, 60).rightClick().whileSneaking()
                .withItem(trumpet);
        scene.overlay().showText(60).text("Sneak and Right-Click while holding one to start playing")
                .pointAt(spot).placeNearTarget();
        scene.idle(70);

        scene.overlay().showControls(spot.add(0, 1, 0), Pointing.DOWN, 70).leftClick();
        scene.overlay().showText(70).text("Hold Left-Click to blow a note")
                .pointAt(spot).placeNearTarget().attachKeyFrame();
        scene.effects().emitParticles(spot.add(-0.4, 0.5, 0),
                (level, x, y, z) -> level.addParticle(ModParticles.SOUND_RING.get(), x, y, z, -0.12, 0, 0), 1, 60);
        scene.effects().emitParticles(spot.add(-0.4, 0.7, 0),
                (level, x, y, z) -> level.addParticle(ParticleTypes.NOTE, x, y, z, 0.3, 0, 0), 0.2F, 60);
        scene.idle(80);

        scene.overlay().showText(80).text("Move the mouse up and down to choose a harmonic on the meter")
                .pointAt(spot).placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(90)
                .text("The three valve keys (J, K and L by default) lower the note, just like on a real trumpet")
                .pointAt(spot).placeNearTarget().attachKeyFrame();
        scene.idle(100);

        scene.overlay().showText(70).text("Hold Sneak to bend the pitch between harmonics")
                .pointAt(spot).placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(70).text("Sneak and Right-Click again, or press Esc, to stop playing")
                .pointAt(spot).placeNearTarget().attachKeyFrame();
        scene.idle(80);
        scene.markAsFinished();
    }

    private TrumpetScenes() {}
}
