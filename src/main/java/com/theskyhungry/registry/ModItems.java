package com.theskyhungry.registry;

import com.theskyhungry.TheSkyHungry;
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
    private ModItems() {}
}
