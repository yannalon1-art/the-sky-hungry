package com.theskyhungry.dimension;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public final class SkyRealmTeleporter {
    private static final String RETURN_DATA = "theskyhungry_sky_return";

    private SkyRealmTeleporter() {}

    public static boolean enter(ServerPlayer player, ServerLevel target) {
        if (!player.serverLevel().dimension().equals(SkyRealm.DIMENSION)) {
            CompoundTag returnData = new CompoundTag();
            returnData.putString("dimension", player.serverLevel().dimension().location().toString());
            returnData.putDouble("x", player.getX());
            returnData.putDouble("y", player.getY());
            returnData.putDouble("z", player.getZ());
            returnData.putFloat("yaw", player.getYRot());
            returnData.putFloat("pitch", player.getXRot());
            player.getPersistentData().put(RETURN_DATA, returnData);
        }

        SkyRealmIslands.generate(target);
        player.teleportTo(target, SkyRealmIslands.SPAWN_X, SkyRealmIslands.SPAWN_Y,
                SkyRealmIslands.SPAWN_Z, player.getYRot(), player.getXRot());
        return true;
    }

    public static boolean returnToOrigin(ServerPlayer player, MinecraftServer server) {
        CompoundTag returnData = player.getPersistentData().getCompound(RETURN_DATA);
        ResourceLocation location = ResourceLocation.tryParse(returnData.getString("dimension"));
        ServerLevel target = location == null ? null
                : server.getLevel(ResourceKey.create(Registries.DIMENSION, location));
        if (target == null) target = server.overworld();

        double x = returnData.contains("x") ? returnData.getDouble("x") : target.getSharedSpawnPos().getX() + 0.5D;
        double y = returnData.contains("y") ? returnData.getDouble("y") : target.getSharedSpawnPos().getY();
        double z = returnData.contains("z") ? returnData.getDouble("z") : target.getSharedSpawnPos().getZ() + 0.5D;
        float yaw = returnData.getFloat("yaw");
        float pitch = returnData.getFloat("pitch");

        player.getPersistentData().remove(RETURN_DATA);
        player.teleportTo(target, x, y, z, yaw, pitch);
        return true;
    }
}
