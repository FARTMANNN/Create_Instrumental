package com.createinstrumental.registry;

import com.createinstrumental.CreateInstrumental;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, CreateInstrumental.MOD_ID);

    /** A brass ring that leaves the bell and spreads out, like a sound wave. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SOUND_RING =
            PARTICLES.register("sound_ring", () -> new SimpleParticleType(false));

    private ModParticles() {}
}
