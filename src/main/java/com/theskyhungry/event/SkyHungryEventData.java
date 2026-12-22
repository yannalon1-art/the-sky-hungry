package com.theskyhungry.event;

import com.theskyhungry.network.ModNetwork;
import com.theskyhungry.network.SyncSkyEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/** Server-authoritative event state. */
public final class SkyHungryEventData {
    public static final long EVENT_DURATION_TICKS = 600L; // 30 segundos (20 ticks = 1 segundo)
    private static boolean active;
    private static long remainingTicks;
    private SkyHungryEventData() {}

    public static boolean isActive() { return active; }
    public static long getRemainingTicks() { return remainingTicks; }

    public static void start(MinecraftServer server) {
        if (active) return;
        active = true;
        remainingTicks = EVENT_DURATION_TICKS;
        ModNetwork.syncEvent(server, true);
        Component warning = Component.literal("IT IS LOOKING DOWN.").withStyle(s -> s.withColor(0x8B0000).withBold(true));
        for (ServerPlayer player : server.getPlayerList().getPlayers()) player.displayClientMessage(warning, true);
    }

    public static void stop(MinecraftServer server) {
        if (!active) return;
        active = false;
        remainingTicks = 0;
        ModNetwork.syncEvent(server, false);
    }

    /** Impede que o evento passe de um mundo para outro na mesma sessão. */
    static void reset() {
        active = false;
        remainingTicks = 0;
    }

    public static void tick(MinecraftServer server) {
        if (active && --remainingTicks <= 0) stop(server);
    }
}
