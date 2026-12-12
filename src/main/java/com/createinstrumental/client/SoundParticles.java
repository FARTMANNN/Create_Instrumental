package com.createinstrumental.client;

import com.createinstrumental.music.Instrument;
import com.createinstrumental.registry.ModParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Particles while blowing: brass sound rings pushed out of the bell, plus a music
 * note now and then, coloured by the note being played (one colour per pitch class).
 */
public final class SoundParticles {
    private static int tick;

    public static void tick(Player player, double writtenPitch, Instrument instrument) {
        tick++;
        Vec3 bell = bellPosition(player, instrument);
        Vec3 forward = Vec3.directionFromRotation(0F, player.yBodyRot);
        if (tick % 3 == 0) {
            double spread = 0.02;
            player.level().addParticle(ModParticles.SOUND_RING.get(), bell.x, bell.y, bell.z,
                    forward.x * 0.18 + (player.getRandom().nextDouble() - 0.5) * spread,
                    (player.getRandom().nextDouble() - 0.5) * spread,
                    forward.z * 0.18 + (player.getRandom().nextDouble() - 0.5) * spread);
        }
        if (tick % 10 == 0) {
            // The note particle reads its colour from the x speed, 0..1 around the colour wheel.
            double colour = Math.floorMod(Math.round(writtenPitch), 12) / 12.0;
            player.level().addParticle(ParticleTypes.NOTE, bell.x, bell.y + 0.15, bell.z, colour, 0, 0);
        }
    }

    /** A short puff from the bell, for a left click outside Playing Mode. */
    public static void puff(Player player, Instrument instrument) {
        Vec3 bell = bellPosition(player, instrument);
        Vec3 forward = Vec3.directionFromRotation(0F, player.yBodyRot);
        for (int i = 0; i < 3; i++) {
            double speed = 0.1 + i * 0.05;
            player.level().addParticle(ModParticles.SOUND_RING.get(), bell.x, bell.y, bell.z,
                    forward.x * speed, 0, forward.z * speed);
        }
    }

    /**
     * Roughly where the bell sits: the trumpet's in front of the face, a little low and right;
     * the trombone's further out, to the player's left, about level with the chin.
     */
    public static Vec3 bellPosition(Player player, Instrument instrument) {
        float yaw = player.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        if (instrument == Instrument.TROMBONE) {
            return player.position()
                    .add(0, player.getEyeHeight() - 0.2, 0)
                    .add(forward.scale(1.5))
                    .add(right.scale(-0.22));
        }
        return player.position()
                .add(0, player.getEyeHeight() - 0.15, 0)
                .add(forward.scale(1.3))
                .add(right.scale(-0.02));
    }

    private SoundParticles() {}
}
