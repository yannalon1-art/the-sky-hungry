package com.theskyhungry.registry;

import com.theskyhungry.TheSkyHungry;
import com.theskyhungry.entity.ObserverEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TheSkyHungry.MODID);

    public static final RegistryObject<EntityType<ObserverEntity>> OBSERVER = ENTITY_TYPES.register("observer",
            () -> EntityType.Builder.of(ObserverEntity::new, MobCategory.AMBIENT)
                    .sized(1.0F, 2.5F)
                    .clientTrackingRange(10)
                    .build(TheSkyHungry.MODID + ":observer"));

    private ModEntities() {}
}
