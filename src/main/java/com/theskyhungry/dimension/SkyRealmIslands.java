package com.theskyhungry.dimension;

import com.theskyhungry.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public final class SkyRealmIslands {
    public static final double SPAWN_X = 0.5D;
    public static final double SPAWN_Y = 129.0D;
    public static final double SPAWN_Z = 0.5D;
    private static final int CENTRAL_Y = 128;

    private SkyRealmIslands() {}

    public static void generate(ServerLevel level) {
        SkyRealmIslandData data = SkyRealmIslandData.get(level);
        if (data.isGenerated()) return;

        makeIsland(level, 0, CENTRAL_Y, 0, 14, false);
        makeIsland(level, 35, 131, 0, 8, false);
        makeIsland(level, -35, 125, 0, 8, false);
        makeIsland(level, 0, 125, 35, 8, false);
        makeIsland(level, 0, 131, -35, 8, false);

        makeIsland(level, 72, 120, 0, 8, true);
        makeIsland(level, -72, 120, 0, 8, true);
        makeIsland(level, 0, 116, 72, 8, true);
        makeIsland(level, 0, 120, -72, 8, true);

        bridge(level, 0, CENTRAL_Y, 0, 35, 131, 0, false);
        bridge(level, 0, CENTRAL_Y, 0, -35, 125, 0, false);
        bridge(level, 0, CENTRAL_Y, 0, 0, 125, 35, false);
        bridge(level, 0, CENTRAL_Y, 0, 0, 131, -35, false);
        bridge(level, 35, 131, 0, 72, 120, 0, true);
        bridge(level, -35, 125, 0, -72, 120, 0, true);
        bridge(level, 0, 125, 35, 0, 116, 72, true);
        bridge(level, 0, 131, -35, 0, 120, -72, true);

        data.markGenerated();
    }

    private static void makeIsland(ServerLevel level, int centerX, int surfaceY, int centerZ,
                                   int radius, boolean corrupted) {
        BlockState cloud = (corrupted ? ModBlocks.BLACK_CLOUD : ModBlocks.WHITE_CLOUD).get().defaultBlockState();
        BlockState stone = (corrupted ? ModBlocks.CRACKED_MARBLE : ModBlocks.CELESTIAL_MARBLE).get().defaultBlockState();
        BlockState metal = (corrupted ? ModBlocks.RUSTED_GOLD : ModBlocks.PALE_GOLD).get().defaultBlockState();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distanceSquared = (double) dx * dx + (double) dz * dz;
                double normalizedDistance = distanceSquared / ((double) radius * radius);
                if (normalizedDistance > 1.0D) continue;

                int thickness = 2 + (int) Math.ceil((1.0D - normalizedDistance) * 5.0D);
                for (int depth = 0; depth < thickness; depth++) {
                    BlockState state = depth == 0 ? cloud : stone;
                    if (depth > 1 && Math.floorMod(dx * 3 + dz * 5, 13) == 0) state = metal;
                    level.setBlock(new BlockPos(centerX + dx, surfaceY - depth, centerZ + dz),
                            state, 3);
                }
            }
        }

        BlockState crystal = (corrupted ? ModBlocks.RED_CRYSTAL : ModBlocks.LIGHT_CRYSTAL)
                .get().defaultBlockState();
        int[][] crystalOffsets = {{-3, -3}, {-3, 3}, {3, -3}, {3, 3}};
        for (int[] offset : crystalOffsets) {
            level.setBlock(new BlockPos(centerX + offset[0], surfaceY + 1, centerZ + offset[1]),
                    crystal, 3);
        }
    }

    private static void bridge(ServerLevel level, int startX, int startY, int startZ,
                               int endX, int endY, int endZ, boolean corrupted) {
        int steps = Math.max(Math.abs(endX - startX), Math.abs(endZ - startZ));
        BlockState surface = (corrupted ? ModBlocks.BLACK_CLOUD : ModBlocks.WHITE_CLOUD)
                .get().defaultBlockState();
        BlockState underside = (corrupted ? ModBlocks.CRACKED_MARBLE : ModBlocks.CELESTIAL_MARBLE)
                .get().defaultBlockState();

        for (int step = 0; step <= steps; step++) {
            double progress = steps == 0 ? 0.0D : (double) step / steps;
            int x = (int) Math.round(startX + (endX - startX) * progress);
            int y = (int) Math.round(startY + (endY - startY) * progress);
            int z = (int) Math.round(startZ + (endZ - startZ) * progress);
            for (int width = -1; width <= 1; width++) {
                int bridgeX = x + (startZ == endZ ? 0 : width);
                int bridgeZ = z + (startX == endX ? 0 : width);
                level.setBlock(new BlockPos(bridgeX, y, bridgeZ), surface, 3);
                level.setBlock(new BlockPos(bridgeX, y - 1, bridgeZ), underside, 3);
            }
        }
    }
}
