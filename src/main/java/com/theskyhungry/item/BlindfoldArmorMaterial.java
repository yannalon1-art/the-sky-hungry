package com.theskyhungry.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.crafting.Ingredient;

public final class BlindfoldArmorMaterial implements ArmorMaterial {
    public static final BlindfoldArmorMaterial INSTANCE = new BlindfoldArmorMaterial();
    private BlindfoldArmorMaterial() {}
    @Override public int getDurabilityForType(ArmorItem.Type type) { return 165; }
    @Override public int getDefenseForType(ArmorItem.Type type) { return type == ArmorItem.Type.HELMET ? 1 : 0; }
    @Override public int getEnchantmentValue() { return 10; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(net.minecraft.world.item.Items.BLACK_WOOL); }
    @Override public String getName() { return "theskyhungry:tinted_blindfold"; }
    @Override public float getToughness() { return 0.0F; }
    @Override public float getKnockbackResistance() { return 0.0F; }
}
