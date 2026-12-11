package com.createinstrumental.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Brass ring that drifts out of the bell, grows and fades. */
public class SoundRingParticle extends TextureSheetParticle {
    private final float startSize;

    protected SoundRingParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz,
                                SpriteSet sprites) {
        super(level, x, y, z);
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.friction = 0.86F;
        this.gravity = 0F;
        this.hasPhysics = false;
        this.lifetime = 14 + random.nextInt(4);
        this.startSize = 0.05F;
        this.quadSize = startSize;
        pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float progress = (float) age / lifetime;
        this.quadSize = startSize + progress * 0.12F;
        this.alpha = 0.75F * (1F - progress * progress);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double dx, double dy, double dz) {
            return new SoundRingParticle(level, x, y, z, dx, dy, dz, sprites);
        }
    }
}
