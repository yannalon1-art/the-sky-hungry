package com.theskyhungry.event;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class SkyHungryProgressData extends SavedData {
    private static final String DATA_NAME = "theskyhungry_progress";
    private static final String THIRD_DAY_OBSERVER_KEY = "third_day_observer_spawned";

    private boolean thirdDayObserverSpawned;

    public static SkyHungryProgressData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
                SkyHungryProgressData::load, SkyHungryProgressData::new, DATA_NAME);
    }

    private static SkyHungryProgressData load(CompoundTag tag) {
        SkyHungryProgressData data = new SkyHungryProgressData();
        data.thirdDayObserverSpawned = tag.getBoolean(THIRD_DAY_OBSERVER_KEY);
        return data;
    }

    public boolean hasSpawnedThirdDayObserver() {
        return thirdDayObserverSpawned;
    }

    public void markThirdDayObserverSpawned() {
        thirdDayObserverSpawned = true;
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean(THIRD_DAY_OBSERVER_KEY, thirdDayObserverSpawned);
        return tag;
    }
}
