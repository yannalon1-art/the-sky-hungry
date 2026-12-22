package com.theskyhungry.registry;

import com.theskyhungry.TheSkyHungry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModParticles {
    public static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, TheSkyHungry.MODID);
    public static final RegistryObject<SimpleParticleType> ASH_PARTICLE =
            PARTICLES.register("ash_particle", () -> new SimpleParticleType(false));
    private ModParticles() {}
}
