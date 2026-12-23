package com.theskyhungry.event;

import com.theskyhungry.command.SkyHungryCommand;
import com.theskyhungry.network.ModNetwork;
import com.theskyhungry.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ServerEvents {
    private static final Map<UUID, Integer> LOOK_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> EXPOSED_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> ABDUCTION_DAMAGE_TICKS = new HashMap<>();
    private static final Map<UUID, Boolean> MOD_LEVITATION = new HashMap<>();
    private ServerEvents() {}

    @SubscribeEvent public static void registerCommands(RegisterCommandsEvent event) {
        SkyHungryCommand.register(event.getDispatcher());
    }

    @SubscribeEvent public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            ModNetwork.syncToPlayer(player, SkyHungryEventData.isActive());
    }

    @SubscribeEvent public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        LOOK_TICKS.remove(id); EXPOSED_TICKS.remove(id); ABDUCTION_DAMAGE_TICKS.remove(id); MOD_LEVITATION.remove(id);
    }

    @SubscribeEvent public static void serverStopped(ServerStoppedEvent event) {
        LOOK_TICKS.clear(); EXPOSED_TICKS.clear(); ABDUCTION_DAMAGE_TICKS.clear(); MOD_LEVITATION.clear();
        SkyHungryEventData.reset();
    }

    @SubscribeEvent public static void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        ServerLevel overworld = server.overworld();
        long dayTime = overworld.getDayTime();
        long day = Math.floorDiv(dayTime, 24000L);
        long timeOfDay = Math.floorMod(dayTime, 24000L);
        SkyHungryProgressData progress = SkyHungryProgressData.get(overworld);
        if (!progress.hasSpawnedThirdDayObserver() && day >= 2
                && timeOfDay >= 13000 && timeOfDay < 23000) {
            ServerPlayer target = server.getPlayerList().getPlayers().stream()
                    .filter(player -> player.serverLevel() == overworld)
                    .findFirst().orElse(null);
            if (target != null && spawnObserverNear(overworld, target)) {
                progress.markThirdDayObserverSpawned();
                if (!SkyHungryEventData.isActive()) SkyHungryEventData.start(server);
            }
        }
        SkyHungryEventData.tick(server);
        if (!SkyHungryEventData.isActive()) {
            LOOK_TICKS.clear(); EXPOSED_TICKS.clear(); ABDUCTION_DAMAGE_TICKS.clear(); MOD_LEVITATION.clear();
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) handlePlayer(player);
    }

    private static boolean spawnObserverNear(ServerLevel level, ServerPlayer player) {
        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            int distance = 8 + level.random.nextInt(9);
            int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos position = new BlockPos(x, y, z);
            if (!level.getBlockState(position.below()).blocksMotion()
                    || !level.getBlockState(position).isAir()
                    || !level.getBlockState(position.above()).isAir()) continue;

            Entity observer = ModEntities.OBSERVER.get().create(level);
            if (observer == null) return false;
            observer.moveTo(x + 0.5D, y, z + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
            if (level.noCollision(observer) && level.addFreshEntity(observer)) return true;
        }
        return false;
    }

    private static void handlePlayer(ServerPlayer player) {
        UUID id = player.getUUID();
        boolean blindfold = player.getItemBySlot(EquipmentSlot.HEAD).is(com.theskyhungry.registry.ModItems.TINTED_BLINDFOLD.get());
        if (player.getXRot() < -60.0F && !blindfold) {
            int ticks = LOOK_TICKS.merge(id, 1, Integer::sum);
            if (ticks >= 30) { punishLooking(player); LOOK_TICKS.put(id, 0); }
        } else LOOK_TICKS.put(id, 0);

        // Fadiga (Mining Fatigue) durante o evento; some até 2 s depois do fim.
        MobEffectInstance fatigue = player.getEffect(MobEffects.DIG_SLOWDOWN);
        if (fatigue == null || fatigue.getDuration() <= 20)
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 40, 0));

        boolean exposed = player.level().canSeeSky(player.blockPosition()) && player.getY() < 200.0D;
        if (exposed) {
            int ticks = EXPOSED_TICKS.merge(id, 1, Integer::sum);
            if (ticks >= 120) {
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 3, 2, true, true, true));
                MOD_LEVITATION.put(id, true);
                int damageTicks = ABDUCTION_DAMAGE_TICKS.merge(id, 1, Integer::sum);
                if (damageTicks >= 40) {
                    player.hurt(player.damageSources().magic(), 2.0F);
                    ABDUCTION_DAMAGE_TICKS.put(id, 0);
                }
            }
        } else {
            EXPOSED_TICKS.put(id, 0);
            ABDUCTION_DAMAGE_TICKS.put(id, 0);
            removeOurLevitation(player, id);
        }
        if (player.getY() >= 200.0D) {
            EXPOSED_TICKS.put(id, 0); ABDUCTION_DAMAGE_TICKS.put(id, 0); removeOurLevitation(player, id);
        }
    }

    private static void removeOurLevitation(ServerPlayer player, UUID id) {
        if (MOD_LEVITATION.remove(id) != null) {
            MobEffectInstance effect = player.getEffect(MobEffects.LEVITATION);
            if (effect != null && effect.getAmplifier() == 2) player.removeEffect(MobEffects.LEVITATION);
        }
    }

    private static void punishLooking(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
        player.hurt(player.damageSources().magic(), 4.0F);
        player.playNotifySound(net.minecraft.sounds.SoundEvents.AMBIENT_CAVE.value(), net.minecraft.sounds.SoundSource.AMBIENT, 1.0F, 0.45F);
        player.playNotifySound(net.minecraft.sounds.SoundEvents.WARDEN_HEARTBEAT, net.minecraft.sounds.SoundSource.AMBIENT, 0.8F, 0.65F);
    }
}
