package com.theskyhungry.network;

import com.theskyhungry.TheSkyHungry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TheSkyHungry.MODID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static int packetId;
    private ModNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(SyncSkyEventPacket.class, packetId++)
                .encoder(SyncSkyEventPacket::encode)
                .decoder(SyncSkyEventPacket::decode)
                .consumerMainThread(SyncSkyEventPacket::handle)
                .add();
        CHANNEL.messageBuilder(SyncSkyCorruptionPacket.class, packetId++)
                .encoder(SyncSkyCorruptionPacket::encode)
                .decoder(SyncSkyCorruptionPacket::decode)
                .consumerMainThread(SyncSkyCorruptionPacket::handle)
                .add();
    }

    public static void syncEvent(MinecraftServer server, boolean active) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), new SyncSkyEventPacket(active));
    }

    public static void syncToPlayer(ServerPlayer player, boolean active) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncSkyEventPacket(active));
    }

    public static void syncCorruption(ServerPlayer player, int stage) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncSkyCorruptionPacket(stage));
    }
}
