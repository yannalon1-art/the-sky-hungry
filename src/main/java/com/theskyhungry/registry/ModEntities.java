package com.theskyhungry.registry;

import com.theskyhungry.TheSkyHungry;
import com.theskyhungry.entity.DevourerEntity;
import com.theskyhungry.entity.ObserverEntity;
import com.theskyhungry.entity.SkyDevourerFinalEntity;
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
    public static final RegistryObject<EntityType<DevourerEntity>> DEVOURER = ENTITY_TYPES.register("devourer",
            () -> EntityType.Builder.of(DevourerEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 2.8F)
                    .clientTrackingRange(10)
                    .build(TheSkyHungry.MODID + ":devourer"));
    public static final RegistryObject<EntityType<SkyDevourerFinalEntity>> SKY_DEVOURER_FINAL =
            ENTITY_TYPES.register("sky_devourer_final",
                    () -> EntityType.Builder.of(SkyDevourerFinalEntity::new, MobCategory.MONSTER)
                            .sized(0.8F, 2.0F)
                            .fireImmune()
                            .clientTrackingRange(10)
                            .build(TheSkyHungry.MODID + ":sky_devourer_final"));

    private ModEntities() {}
}
