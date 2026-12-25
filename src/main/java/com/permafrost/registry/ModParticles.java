package com.permafrost.registry;

import com.permafrost.Permafrost;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Permafrost.MODID);

    /** Те же "снежинки", только коричневые: сыплются из сита при просеивании земли. */
    public static final RegistryObject<SimpleParticleType> DIRT_FLAKE =
            PARTICLES.register("dirt_flake", () -> new SimpleParticleType(false));

    private ModParticles() {}
}
