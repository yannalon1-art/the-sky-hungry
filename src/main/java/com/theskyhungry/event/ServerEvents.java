package com.theskyhungry.event;

import com.theskyhungry.command.SkyHungryCommand;
import com.theskyhungry.dimension.SkyRealm;
import com.theskyhungry.dimension.SkyRealmIslands;
import com.theskyhungry.dimension.SkyRealmTeleporter;
import com.theskyhungry.entity.DevourerEntity;
import com.theskyhungry.entity.SkyDevourerFinalEntity;
import com.theskyhungry.network.ModNetwork;
import com.theskyhungry.registry.ModEntities;
import com.theskyhungry.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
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
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.syncToPlayer(player, SkyHungryEventData.isActive());
            ModNetwork.syncCorruption(player, player.getPersistentData().getInt("theskyhungry_corruption_stage"));
        }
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
        tickStoryProgress(server, overworld, progress, day);
        if (!progress.hasStartedThirdDayEvent() && day >= 2
                && timeOfDay >= 13000 && timeOfDay < 23000) {
            progress.markThirdDayEventStarted();
            if (!SkyHungryEventData.isActive()) SkyHungryEventData.start(server);
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) tickSkyCorruption(player);
        SkyHungryEventData.tick(server);
        if (!SkyHungryEventData.isActive()) {
            LOOK_TICKS.clear(); EXPOSED_TICKS.clear(); ABDUCTION_DAMAGE_TICKS.clear(); MOD_LEVITATION.clear();
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) handlePlayer(player);
    }

    private static void tickStoryProgress(MinecraftServer server, ServerLevel overworld,
                                          SkyHungryProgressData progress, long day) {
        ServerPlayer player = server.getPlayerList().getPlayers().stream()
                .filter(candidate -> candidate.serverLevel() == overworld)
                .findFirst().orElse(null);
        if (player == null) return;

        if (!progress.hasGeneratedTemple() && day >= 1) {
            BlockPos center = player.blockPosition().offset(24, 0, 24);
            BlockPos crystal = OverworldTemple.generate(overworld, center);
            progress.markTempleGenerated(crystal);
            player.sendSystemMessage(Component.literal("A broken temple has appeared in the Overworld."));
        }

        if (progress.wasRitualInterrupted() && !progress.hasSpawnedDevourer() && day >= 2) {
            Entity entity = ModEntities.DEVOURER.get().create(overworld);
            if (entity instanceof DevourerEntity devourer) {
                BlockPos origin = player.blockPosition();
                double angle = overworld.random.nextDouble() * Math.PI * 2.0D;
                int x = origin.getX() + (int) Math.round(Math.cos(angle) * 12.0D);
                int z = origin.getZ() + (int) Math.round(Math.sin(angle) * 12.0D);
                int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                devourer.moveTo(x + 0.5D, y, z + 0.5D, overworld.random.nextFloat() * 360.0F, 0.0F);
                if (overworld.addFreshEntity(devourer)) {
                    progress.markDevourerSpawned();
                    player.sendSystemMessage(Component.literal("THE DEVOURER HAS AWAKENED."));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD
                || !event.getState().is(ModBlocks.RED_CRYSTAL.get())) return;
        SkyHungryProgressData progress = SkyHungryProgressData.get(level);
        if (!progress.isRitualCrystal(event.getPos())) return;

        progress.interruptRitual();
        event.getPlayer().displayClientMessage(
                Component.translatable("message.theskyhungry.you_will_pay")
                        .withStyle(style -> style.withColor(0xAA0000).withBold(true)), false);
    }

    @SubscribeEvent
    public static void onPlayerKilled(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getSource().getEntity() instanceof DevourerEntity)
                && !(event.getSource().getEntity() instanceof SkyDevourerFinalEntity)) return;
        ServerLevel sky = player.getServer().getLevel(SkyRealm.DIMENSION);
        if (sky == null) return;

        event.setCanceled(true);
        ArmorStand remains = new ArmorStand(player.serverLevel(), player.getX(), player.getY(), player.getZ());
        remains.setCustomName(Component.literal(player.getName().getString()));
        remains.setCustomNameVisible(true);
        remains.setShowArms(true);
        remains.setNoBasePlate(true);
        player.serverLevel().addFreshEntity(remains);
        player.getInventory().dropAll();
        player.setHealth(Math.max(1.0F, player.getMaxHealth() * 0.25F));
        player.clearFire();
        player.getPersistentData().putDouble("theskyhungry_corruption_walked", 0.0D);
        player.getPersistentData().putInt("theskyhungry_corruption_stage", 0);
        SkyRealmTeleporter.enter(player, sky);
        ModNetwork.syncCorruption(player, 0);
        player.sendSystemMessage(Component.literal("Your soul has been taken to the Sky Realm."));
    }

    private static void tickSkyCorruption(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!player.serverLevel().dimension().equals(SkyRealm.DIMENSION)) {
            if (data.getInt("theskyhungry_corruption_stage") != 0) {
                data.putInt("theskyhungry_corruption_stage", 0);
                data.putInt("theskyhungry_corruption_return_timer", 0);
                ModNetwork.syncCorruption(player, 0);
            }
            data.putBoolean("theskyhungry_corruption_tracking", false);
            return;
        }

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        if (!data.getBoolean("theskyhungry_corruption_tracking")) {
            SkyRealmTeleporter.setLastPosition(data, x, y, z);
            ModNetwork.syncCorruption(player, data.getInt("theskyhungry_corruption_stage"));
            return;
        }

        double dx = x - data.getDouble("theskyhungry_corruption_last_x");
        double dz = z - data.getDouble("theskyhungry_corruption_last_z");
        double movement = Math.sqrt(dx * dx + dz * dz);
        if (player.onGround() && movement <= 1.0D) {
            data.putDouble("theskyhungry_corruption_walked",
                    data.getDouble("theskyhungry_corruption_walked") + movement);
        }
        SkyRealmTeleporter.setLastPosition(data, x, y, z);

        double walked = data.getDouble("theskyhungry_corruption_walked");
        int stage = walked >= 31.0D ? 5 : walked >= 30.0D ? 4 : walked >= 28.0D ? 3
                : walked >= 25.0D ? 2 : walked >= 20.0D ? 1 : 0;
        int oldStage = data.getInt("theskyhungry_corruption_stage");
        if (stage > oldStage) {
            data.putInt("theskyhungry_corruption_stage", stage);
            ModNetwork.syncCorruption(player, stage);
            SkyRealmIslands.corruptClouds(player.serverLevel(), stage);
            spawnObservers(player, stage);
            player.displayClientMessage(Component.literal(corruptionMessage(stage)), true);
        }

        if (stage >= 5) {
            int timer = data.getInt("theskyhungry_corruption_return_timer") + 1;
            data.putInt("theskyhungry_corruption_return_timer", timer);
            if (timer >= 40) {
                SkyRealmTeleporter.returnToOrigin(player, player.getServer());
                ModNetwork.syncCorruption(player, 0);
                player.sendSystemMessage(Component.literal("You have awakened in the Overworld."));
            }
        }
    }

    private static String corruptionMessage(int stage) {
        return switch (stage) {
            case 1 -> "THE SKY IS BEGINNING TO CORRUPT.";
            case 2 -> "RUN.";
            case 3 -> "YOU SHOULD NOT BE HERE.";
            case 4 -> "THE SKY HAS TURNED AGAINST YOU.";
            default -> "THE SKY IS COMPLETELY CORRUPTED.";
        };
    }

    private static void spawnObservers(ServerPlayer player, int stage) {
        int count = Math.max(0, stage - 1);
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < count; i++) {
            Entity entity = ModEntities.OBSERVER.get().create(level);
            if (entity == null) continue;
            double angle = (Math.PI * 2.0D * i / Math.max(1, count)) + level.random.nextDouble() * 0.3D;
            double distance = 14.0D + level.random.nextDouble() * 5.0D;
            entity.moveTo(player.getX() + Math.cos(angle) * distance,
                    player.getY() + level.random.nextInt(5) - 2,
                    player.getZ() + Math.sin(angle) * distance,
                    (float) Math.toDegrees(angle) + 180.0F, 0.0F);
            level.addFreshEntity(entity);
        }
    }

    public static boolean generateTempleForTest(ServerPlayer player) {
        if (player.serverLevel() != player.getServer().overworld()) return false;
        SkyHungryProgressData progress = SkyHungryProgressData.get(player.getServer().overworld());
        if (progress.hasGeneratedTemple()) return false;
        BlockPos crystal = OverworldTemple.generate(player.getServer().overworld(),
                player.blockPosition().offset(24, 0, 24));
        progress.markTempleGenerated(crystal);
        return true;
    }

    public static boolean spawnDevourerForTest(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Entity entity = ModEntities.DEVOURER.get().create(level);
        if (entity == null) return false;
        entity.moveTo(player.getX() + 6.0D, player.getY(), player.getZ() + 6.0D,
                player.getYRot(), 0.0F);
        return level.addFreshEntity(entity);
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
