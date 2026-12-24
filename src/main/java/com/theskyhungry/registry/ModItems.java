package com.theskyhungry.registry;

import com.theskyhungry.TheSkyHungry;
import net.minecraftforge.common.ForgeSpawnEggItem;
import com.theskyhungry.item.BlindfoldArmorMaterial;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TheSkyHungry.MODID);
    public static final RegistryObject<Item> TINTED_BLINDFOLD = ITEMS.register("tinted_blindfold",
            () -> new ArmorItem(BlindfoldArmorMaterial.INSTANCE, ArmorItem.Type.HELMET, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> OBSERVER_SPAWN_EGG = ITEMS.register("observer_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> ModEntities.OBSERVER.get(), 0x28232D, 0xA60D18, new Item.Properties()));
    public static final RegistryObject<Item> DEVOURER_SPAWN_EGG = ITEMS.register("devourer_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> ModEntities.DEVOURER.get(), 0x211319, 0xC31625, new Item.Properties()));
    private ModItems() {}
}
