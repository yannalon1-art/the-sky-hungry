package com.theskyhungry.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public final class SyncSkyEventPacket {
    private final boolean active;
    public SyncSkyEventPacket(boolean active) { this.active = active; }
    public static void encode(SyncSkyEventPacket packet, FriendlyByteBuf buffer) { buffer.writeBoolean(packet.active); }
    public static SyncSkyEventPacket decode(FriendlyByteBuf buffer) { return new SyncSkyEventPacket(buffer.readBoolean()); }
    public static void handle(SyncSkyEventPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.theskyhungry.event.ClientEvents.setEventActive(packet.active)));
        context.get().setPacketHandled(true);
    }
}
