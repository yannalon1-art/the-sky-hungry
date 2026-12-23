package com.theskyhungry.dimension;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class SkyRealmIslandData extends SavedData {
    private static final String DATA_NAME = "theskyhungry_sky_islands";
    private boolean generated;

    public static SkyRealmIslandData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                SkyRealmIslandData::load, SkyRealmIslandData::new, DATA_NAME);
    }

    private static SkyRealmIslandData load(CompoundTag tag) {
        SkyRealmIslandData data = new SkyRealmIslandData();
        data.generated = tag.getBoolean("generated");
        return data;
    }

    public boolean isGenerated() {
        return generated;
    }

    public void markGenerated() {
        generated = true;
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("generated", generated);
        return tag;
    }
}
