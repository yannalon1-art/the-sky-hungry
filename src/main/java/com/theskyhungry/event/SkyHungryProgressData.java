package com.theskyhungry.event;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class SkyHungryProgressData extends SavedData {
    private static final String DATA_NAME = "theskyhungry_progress";
    private static final String THIRD_DAY_EVENT_KEY = "third_day_event_started";
    private static final String LEGACY_OBSERVER_KEY = "third_day_observer_spawned";
    private static final String TEMPLE_GENERATED_KEY = "temple_generated";
    private static final String RITUAL_INTERRUPTED_KEY = "ritual_interrupted";
    private static final String DEVOURER_SPAWNED_KEY = "devourer_spawned";
    private static final String CRYSTAL_POS_KEY = "ritual_crystal_pos";

    private boolean thirdDayEventStarted;
    private boolean templeGenerated;
    private boolean ritualInterrupted;
    private boolean devourerSpawned;
    private BlockPos ritualCrystalPos = BlockPos.ZERO;

    public static SkyHungryProgressData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
                SkyHungryProgressData::load, SkyHungryProgressData::new, DATA_NAME);
    }

    private static SkyHungryProgressData load(CompoundTag tag) {
        SkyHungryProgressData data = new SkyHungryProgressData();
        data.thirdDayEventStarted = tag.getBoolean(THIRD_DAY_EVENT_KEY)
                || tag.getBoolean(LEGACY_OBSERVER_KEY);
        data.templeGenerated = tag.getBoolean(TEMPLE_GENERATED_KEY);
        data.ritualInterrupted = tag.getBoolean(RITUAL_INTERRUPTED_KEY);
        data.devourerSpawned = tag.getBoolean(DEVOURER_SPAWNED_KEY);
        if (tag.contains(CRYSTAL_POS_KEY)) {
            data.ritualCrystalPos = BlockPos.of(tag.getLong(CRYSTAL_POS_KEY));
        }
        return data;
    }

    public boolean hasStartedThirdDayEvent() {
        return thirdDayEventStarted;
    }

    public void markThirdDayEventStarted() {
        thirdDayEventStarted = true;
        setDirty();
    }

    public boolean hasGeneratedTemple() {
        return templeGenerated;
    }

    public void markTempleGenerated(BlockPos crystalPos) {
        templeGenerated = true;
        ritualCrystalPos = crystalPos.immutable();
        setDirty();
    }

    public boolean isRitualCrystal(BlockPos pos) {
        return templeGenerated && ritualCrystalPos.equals(pos);
    }

    public void interruptRitual() {
        ritualInterrupted = true;
        setDirty();
    }

    public boolean wasRitualInterrupted() {
        return ritualInterrupted;
    }

    public boolean hasSpawnedDevourer() {
        return devourerSpawned;
    }

    public void markDevourerSpawned() {
        devourerSpawned = true;
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean(THIRD_DAY_EVENT_KEY, thirdDayEventStarted);
        tag.putBoolean(TEMPLE_GENERATED_KEY, templeGenerated);
        tag.putBoolean(RITUAL_INTERRUPTED_KEY, ritualInterrupted);
        tag.putBoolean(DEVOURER_SPAWNED_KEY, devourerSpawned);
        tag.putLong(CRYSTAL_POS_KEY, ritualCrystalPos.asLong());
        return tag;
    }
}
