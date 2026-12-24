package com.theskyhungry.network;

import com.theskyhungry.event.ClientEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public final class SyncSkyCorruptionPacket {
    private final int stage;

    public SyncSkyCorruptionPacket(int stage) {
        this.stage = stage;
    }

    public static void encode(SyncSkyCorruptionPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.stage);
    }

    public static SyncSkyCorruptionPacket decode(FriendlyByteBuf buffer) {
        return new SyncSkyCorruptionPacket(buffer.readVarInt());
    }

    public static void handle(SyncSkyCorruptionPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientEvents.setSkyCorruptionStage(packet.stage)));
        context.get().setPacketHandled(true);
    }
}
