package com.theskyhungry.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public class ObserverEntity extends PathfinderMob {
    public ObserverEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        setNoAi(true);
        setInvulnerable(true);
        setPersistenceRequired();
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
