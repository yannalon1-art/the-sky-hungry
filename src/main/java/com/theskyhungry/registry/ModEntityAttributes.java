package com.theskyhungry.registry;

import com.theskyhungry.TheSkyHungry;
import com.theskyhungry.entity.DevourerEntity;
import com.theskyhungry.entity.ObserverEntity;
import com.theskyhungry.entity.SkyDevourerFinalEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheSkyHungry.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntityAttributes {
    private ModEntityAttributes() {}

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.OBSERVER.get(), ObserverEntity.createAttributes().build());
        event.put(ModEntities.DEVOURER.get(), DevourerEntity.createAttributes().build());
        event.put(ModEntities.SKY_DEVOURER_FINAL.get(), SkyDevourerFinalEntity.createAttributes().build());
    }
}
