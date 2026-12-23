package com.theskyhungry;

import com.theskyhungry.network.ModNetwork;
import com.theskyhungry.registry.ModBlocks;
import com.theskyhungry.registry.ModEntities;
import com.theskyhungry.registry.ModItems;
import com.theskyhungry.registry.ModParticles;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(TheSkyHungry.MODID)
public final class TheSkyHungry {
    public static final String MODID = "theskyhungry";

    public TheSkyHungry() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITY_TYPES.register(modBus);
        ModParticles.PARTICLES.register(modBus);
        MinecraftForge.EVENT_BUS.register(com.theskyhungry.event.ServerEvents.class);
        MinecraftForge.EVENT_BUS.register(com.theskyhungry.event.MobEvents.class);
        ModNetwork.register();
    }
}
