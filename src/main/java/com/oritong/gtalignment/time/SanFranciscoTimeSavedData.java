package com.oritong.gtalignment.time;

import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class SanFranciscoTimeSavedData extends SavedData {
    private static final String DATA_NAME = GtAlignmentMod.MOD_ID + "_san_francisco_time";
    private static final String KEY_INVERTED = "sanFranciscoTimeInverted";
    private static final String KEY_INITIALIZED = "initialized";

    private boolean sanFranciscoTimeInverted;
    private boolean initialized;

    public SanFranciscoTimeSavedData() {
        this.sanFranciscoTimeInverted = false;
        this.initialized = false;
    }

    public static SanFranciscoTimeSavedData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
            SanFranciscoTimeSavedData::load,
            SanFranciscoTimeSavedData::new,
            DATA_NAME
        );
    }

    public static SanFranciscoTimeSavedData load(CompoundTag tag) {
        SanFranciscoTimeSavedData data = new SanFranciscoTimeSavedData();
        data.sanFranciscoTimeInverted = tag.getBoolean(KEY_INVERTED);
        data.initialized = tag.getBoolean(KEY_INITIALIZED);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean(KEY_INVERTED, sanFranciscoTimeInverted);
        tag.putBoolean(KEY_INITIALIZED, initialized);
        return tag;
    }

    public boolean isSanFranciscoTimeInverted() {
        return sanFranciscoTimeInverted;
    }

    public void setSanFranciscoTimeInverted(boolean inverted) {
        if (this.sanFranciscoTimeInverted != inverted) {
            this.sanFranciscoTimeInverted = inverted;
            setDirty();
        }
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void setInitialized(boolean initialized) {
        if (this.initialized != initialized) {
            this.initialized = initialized;
            setDirty();
        }
    }
}
