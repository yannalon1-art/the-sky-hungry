package com.theskyhungry.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class MobEvents {
    private static final Map<UUID, Mob> TRACKED = new HashMap<>();
    /** Gravado no mob para recuperar a IA mesmo após descarregar o chunk, fechar o jogo ou um crash. */
    private static final String NO_AI_TAG = "theskyhungry_original_no_ai";
    private MobEvents() {}

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) return;
        if (mob.getPersistentData().contains(NO_AI_TAG)) restoreAi(mob);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        if (TRACKED.isEmpty()) return;
        for (UUID id : new HashSet<>(TRACKED.keySet())) restoreOne(id);
    }

    private static void restoreAi(Mob mob) {
        mob.setNoAi(mob.getPersistentData().getBoolean(NO_AI_TAG));
        mob.getPersistentData().remove(NO_AI_TAG);
        mob.setXRot(0.0F);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (!SkyHungryEventData.isActive()) {
            restoreTracked(level);
            return;
        }
        Set<UUID> inRange = new HashSet<>();
        for (var player : level.players()) {
            for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(40.0D), MobEvents::isTarget)) {
                UUID id = mob.getUUID();
                if (!inRange.add(id)) continue;
                if (!mob.getPersistentData().contains(NO_AI_TAG))
                    mob.getPersistentData().putBoolean(NO_AI_TAG, mob.isNoAi());
                TRACKED.put(id, mob);
                mob.setNoAi(true);
                mob.setDeltaMovement(0.0D, 0.0D, 0.0D);
                mob.setXRot(Math.max(-90.0F, mob.getXRot() - 3.0F)); // levanta a cabeça em cerca de 1,5 s
                mob.setYHeadRot(mob.getYRot());
                mob.setYBodyRot(mob.getYRot());
                mob.hurtMarked = true;
            }
        }
        for (UUID id : new HashSet<>(TRACKED.keySet())) {
            Mob tracked = TRACKED.get(id);
            if (tracked != null && tracked.level() == level && !inRange.contains(id)) restoreOne(id);
        }
    }

    private static boolean isTarget(Mob mob) {
        return mob instanceof Cow || mob instanceof Sheep || mob instanceof Pig || mob instanceof Chicken || mob instanceof Villager;
    }

    private static void restoreOne(UUID id) {
        Mob mob = TRACKED.remove(id);
        if (mob != null && mob.isAlive() && mob.getPersistentData().contains(NO_AI_TAG)) restoreAi(mob);
    }

    private static void restoreTracked(ServerLevel level) {
        if (TRACKED.isEmpty()) return;
        for (UUID id : new HashSet<>(TRACKED.keySet())) {
            Mob tracked = TRACKED.get(id);
            if (tracked != null && tracked.level() == level) restoreOne(id);
        }
    }
}
