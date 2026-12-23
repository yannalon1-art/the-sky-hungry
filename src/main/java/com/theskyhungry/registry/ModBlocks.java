package com.theskyhungry.registry;

import com.theskyhungry.TheSkyHungry;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TheSkyHungry.MODID);

    public static final RegistryObject<Block> WHITE_CLOUD = register("white_cloud",
            BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.WOOL));
    public static final RegistryObject<Block> CELESTIAL_MARBLE = register("celestial_marble",
            BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final RegistryObject<Block> PALE_GOLD = register("pale_gold",
            BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final RegistryObject<Block> LIGHT_CRYSTAL = register("light_crystal",
            BlockBehaviour.Properties.of().strength(1.5F).lightLevel(state -> 15));
    public static final RegistryObject<Block> BLACK_CLOUD = register("black_cloud",
            BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.WOOL));
    public static final RegistryObject<Block> CRACKED_MARBLE = register("cracked_marble",
            BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final RegistryObject<Block> RUSTED_GOLD = register("rusted_gold",
            BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final RegistryObject<Block> RED_CRYSTAL = register("red_crystal",
            BlockBehaviour.Properties.of().strength(1.5F).lightLevel(state -> 15));

    private ModBlocks() {}

    private static RegistryObject<Block> register(String name, BlockBehaviour.Properties properties) {
        RegistryObject<Block> block = BLOCKS.register(name, () -> new Block(properties));
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
