package com.theskyhungry.dimension;

import com.theskyhungry.TheSkyHungry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public final class SkyRealm {
    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(
            Registries.DIMENSION, new ResourceLocation(TheSkyHungry.MODID, "sky_realm"));

    private SkyRealm() {}
}
