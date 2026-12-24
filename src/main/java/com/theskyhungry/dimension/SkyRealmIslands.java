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
        makeIsland(level, 72, 120, 0, 8, false);
        makeIsland(level, -72, 120, 0, 8, false);
        makeIsland(level, 0, 116, 72, 8, false);
        makeIsland(level, 0, 120, -72, 8, false);

        bridge(level, 0, CENTRAL_Y, 0, 35, 131, 0, false);
        bridge(level, 0, CENTRAL_Y, 0, -35, 125, 0, false);
        bridge(level, 0, CENTRAL_Y, 0, 0, 125, 35, false);
        bridge(level, 0, CENTRAL_Y, 0, 0, 131, -35, false);
        bridge(level, 35, 131, 0, 72, 120, 0, false);
        bridge(level, -35, 125, 0, -72, 120, 0, false);
        bridge(level, 0, 125, 35, 0, 116, 72, false);
        bridge(level, 0, 131, -35, 0, 120, -72, false);

        data.markGenerated();
    }

    public static void corruptClouds(ServerLevel level, int stage) {
        int[] limits = {0, 10, 25, 50, 75, 100};
        int limit = limits[Math.max(0, Math.min(stage, 5))];
        int[][] islands = {
                {0, CENTRAL_Y, 0, 14}, {35, 131, 0, 8}, {-35, 125, 0, 8},
                {0, 125, 35, 8}, {0, 131, -35, 8}, {72, 120, 0, 8},
                {-72, 120, 0, 8}, {0, 116, 72, 8}, {0, 120, -72, 8}
        };
        for (int[] island : islands) {
            corruptIsland(level, island[0], island[1], island[2], island[3], limit);
        }
        corruptBridge(level, 0, CENTRAL_Y, 0, 35, 131, 0, limit);
        corruptBridge(level, 0, CENTRAL_Y, 0, -35, 125, 0, limit);
        corruptBridge(level, 0, CENTRAL_Y, 0, 0, 125, 35, limit);
        corruptBridge(level, 0, CENTRAL_Y, 0, 0, 131, -35, limit);
        corruptBridge(level, 35, 131, 0, 72, 120, 0, limit);
        corruptBridge(level, -35, 125, 0, -72, 120, 0, limit);
        corruptBridge(level, 0, 125, 35, 0, 116, 72, limit);
        corruptBridge(level, 0, 131, -35, 0, 120, -72, limit);
    }

    public static void restoreClouds(ServerLevel level) {
        int[][] islands = {
                {0, CENTRAL_Y, 0, 14}, {35, 131, 0, 8}, {-35, 125, 0, 8},
                {0, 125, 35, 8}, {0, 131, -35, 8}, {72, 120, 0, 8},
                {-72, 120, 0, 8}, {0, 116, 72, 8}, {0, 120, -72, 8}
        };
        for (int[] island : islands) {
            restoreIsland(level, island[0], island[1], island[2], island[3]);
        }
        restoreBridge(level, 0, CENTRAL_Y, 0, 35, 131, 0);
        restoreBridge(level, 0, CENTRAL_Y, 0, -35, 125, 0);
        restoreBridge(level, 0, CENTRAL_Y, 0, 0, 125, 35);
        restoreBridge(level, 0, CENTRAL_Y, 0, 0, 131, -35);
        restoreBridge(level, 35, 131, 0, 72, 120, 0);
        restoreBridge(level, -35, 125, 0, -72, 120, 0);
        restoreBridge(level, 0, 125, 35, 0, 116, 72);
        restoreBridge(level, 0, 131, -35, 0, 120, -72);
    }

    private static void restoreIsland(ServerLevel level, int centerX, int surfaceY, int centerZ, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) continue;
                int thickness = 2 + (int) Math.ceil((1.0D
                        - ((double) dx * dx + (double) dz * dz) / ((double) radius * radius)) * 5.0D);
                for (int depth = 0; depth < thickness; depth++) {
                    restoreBlock(level, new BlockPos(centerX + dx, surfaceY - depth, centerZ + dz));
                }
            }
        }
    }

    private static void restoreBridge(ServerLevel level, int startX, int startY, int startZ,
                                      int endX, int endY, int endZ) {
        int steps = Math.max(Math.abs(endX - startX), Math.abs(endZ - startZ));
        for (int step = 0; step <= steps; step++) {
            double progress = steps == 0 ? 0.0D : (double) step / steps;
            int x = (int) Math.round(startX + (endX - startX) * progress);
            int y = (int) Math.round(startY + (endY - startY) * progress);
            int z = (int) Math.round(startZ + (endZ - startZ) * progress);
            for (int width = -1; width <= 1; width++) {
                int bridgeX = x + (startZ == endZ ? 0 : width);
                int bridgeZ = z + (startX == endX ? 0 : width);
                restoreBlock(level, new BlockPos(bridgeX, y, bridgeZ));
            }
        }
    }

    private static void restoreBlock(ServerLevel level, BlockPos pos) {
        if (level.getBlockState(pos).is(ModBlocks.BLACK_CLOUD.get())) {
            level.setBlock(pos, ModBlocks.WHITE_CLOUD.get().defaultBlockState(), 3);
        }
    }

    private static void corruptIsland(ServerLevel level, int centerX, int surfaceY, int centerZ,
                                      int radius, int limit) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) continue;
                int thickness = 2 + (int) Math.ceil((1.0D
                        - ((double) dx * dx + (double) dz * dz) / ((double) radius * radius)) * 5.0D);
                for (int depth = 0; depth < thickness; depth++) {
                    corruptBlock(level, new BlockPos(centerX + dx, surfaceY - depth, centerZ + dz), limit);
                }
            }
        }
    }

    private static void corruptBridge(ServerLevel level, int startX, int startY, int startZ,
                                      int endX, int endY, int endZ, int limit) {
        int steps = Math.max(Math.abs(endX - startX), Math.abs(endZ - startZ));
        for (int step = 0; step <= steps; step++) {
            double progress = steps == 0 ? 0.0D : (double) step / steps;
            int x = (int) Math.round(startX + (endX - startX) * progress);
            int y = (int) Math.round(startY + (endY - startY) * progress);
            int z = (int) Math.round(startZ + (endZ - startZ) * progress);
            for (int width = -1; width <= 1; width++) {
                int bridgeX = x + (startZ == endZ ? 0 : width);
                int bridgeZ = z + (startX == endX ? 0 : width);
                corruptBlock(level, new BlockPos(bridgeX, y, bridgeZ), limit);
            }
        }
    }

    private static void corruptBlock(ServerLevel level, BlockPos pos, int limit) {
        long value = pos.asLong();
        int bucket = (int) Math.floorMod(value ^ (value >>> 17) ^ (value << 13), 100L);
        if (bucket < limit && level.getBlockState(pos).is(ModBlocks.WHITE_CLOUD.get())) {
            level.setBlock(pos, ModBlocks.BLACK_CLOUD.get().defaultBlockState(), 3);
        }
    }

    private static void makeIsland(ServerLevel level, int centerX, int surfaceY, int centerZ,
                                   int radius, boolean corrupted) {
        BlockState cloud = (corrupted ? ModBlocks.BLACK_CLOUD : ModBlocks.WHITE_CLOUD).get().defaultBlockState();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distanceSquared = (double) dx * dx + (double) dz * dz;
                double normalizedDistance = distanceSquared / ((double) radius * radius);
                if (normalizedDistance > 1.0D) continue;

                int thickness = 2 + (int) Math.ceil((1.0D - normalizedDistance) * 5.0D);
                for (int depth = 0; depth < thickness; depth++) {
                    level.setBlock(new BlockPos(centerX + dx, surfaceY - depth, centerZ + dz), cloud, 3);
                }
            }
        }
    }

    private static void bridge(ServerLevel level, int startX, int startY, int startZ,
                               int endX, int endY, int endZ, boolean corrupted) {
        int steps = Math.max(Math.abs(endX - startX), Math.abs(endZ - startZ));
        BlockState surface = (corrupted ? ModBlocks.BLACK_CLOUD : ModBlocks.WHITE_CLOUD)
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
            }
        }
    }
}
