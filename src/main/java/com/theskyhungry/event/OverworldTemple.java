package com.theskyhungry.event;

import com.theskyhungry.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public final class OverworldTemple {
    private OverworldTemple() {}

    public static BlockPos generate(ServerLevel level, BlockPos center) {
        int x = center.getX();
        int z = center.getZ();
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos origin = new BlockPos(x, y, z);

        BlockState marble = ModBlocks.CELESTIAL_MARBLE.get().defaultBlockState();
        BlockState gold = ModBlocks.PALE_GOLD.get().defaultBlockState();
        BlockState crystal = ModBlocks.RED_CRYSTAL.get().defaultBlockState();
        BlockState lightCrystal = ModBlocks.LIGHT_CRYSTAL.get().defaultBlockState();

        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                if (Math.abs(dx) == 6 || Math.abs(dz) == 6 || (Math.abs(dx) <= 4 && Math.abs(dz) <= 4)) {
                    level.setBlock(origin.offset(dx, 0, dz), marble, 3);
                }
            }
        }

        for (int[] corner : new int[][]{{-5, -5}, {-5, 5}, {5, -5}, {5, 5}}) {
            for (int height = 1; height <= 3; height++) {
                if (height == 2 && corner[0] == -5 && corner[1] == 5) continue;
                level.setBlock(origin.offset(corner[0], height, corner[1]), marble, 3);
            }
        }

        for (int dx = -3; dx <= 3; dx++) {
            if (Math.abs(dx) != 1) {
                level.setBlock(origin.offset(dx, 1, -5), marble, 3);
            }
        }
        for (int dz = -3; dz <= 3; dz++) {
            if (Math.abs(dz) != 1) {
                level.setBlock(origin.offset(-5, 1, dz), marble, 3);
            }
        }

        level.setBlock(origin.above(), gold, 3);
        BlockPos ritualCrystal = origin.above(2);
        level.setBlock(ritualCrystal, crystal, 3);
        level.setBlock(origin.offset(-3, 1, -3), lightCrystal, 3);
        level.setBlock(origin.offset(3, 1, -3), lightCrystal, 3);
        level.setBlock(origin.offset(3, 1, 3), lightCrystal, 3);

        return ritualCrystal;
    }
}
