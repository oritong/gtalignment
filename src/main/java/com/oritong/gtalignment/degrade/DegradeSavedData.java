package com.oritong.gtalignment.degrade;

import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public final class DegradeSavedData extends SavedData {
    private static final String DATA_NAME = GtAlignmentMod.MOD_ID + "_quantized_hatches";
    private static final String KEY_ENTRIES = "entries";
    private static final String KEY_POS = "pos";
    private static final String KEY_DEGRADED = "degraded";
    private static final String KEY_EXPOSED = "exposed";
    private static final String KEY_FAILS = "rerouteFails";

    private final Map<Long, DegradeRecord> records = new HashMap<>();

    public static DegradeSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            DegradeSavedData::load,
            DegradeSavedData::new,
            DATA_NAME
        );
    }

    public static DegradeSavedData load(CompoundTag tag) {
        DegradeSavedData data = new DegradeSavedData();
        ListTag list = tag.getList(KEY_ENTRIES, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            long pos = entry.getLong(KEY_POS);
            boolean degraded = entry.getBoolean(KEY_DEGRADED);
            boolean exposed = entry.getBoolean(KEY_EXPOSED);
            int fails = Math.max(0, entry.getInt(KEY_FAILS));
            if (degraded || exposed || fails > 0) {
                data.records.put(pos, new DegradeRecord(degraded, exposed, fails));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<Long, DegradeRecord> e : records.entrySet()) {
            DegradeRecord r = e.getValue();
            if (!r.degraded() && !r.exposed() && r.rerouteFails() <= 0) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putLong(KEY_POS, e.getKey());
            entry.putBoolean(KEY_DEGRADED, r.degraded());
            entry.putBoolean(KEY_EXPOSED, r.exposed());
            entry.putInt(KEY_FAILS, r.rerouteFails());
            list.add(entry);
        }
        tag.put(KEY_ENTRIES, list);
        return tag;
    }

    public DegradeRecord getRecord(BlockPos pos) {
        return records.getOrDefault(pos.asLong(), DegradeRecord.empty());
    }

    public void setRecord(BlockPos pos, DegradeRecord record) {
        if (!record.degraded() && !record.exposed() && record.rerouteFails() <= 0) {
            if (records.remove(pos.asLong()) != null) {
                setDirty();
            }
            return;
        }
        records.put(pos.asLong(), record);
        setDirty();
    }

    public boolean remove(BlockPos pos) {
        if (records.remove(pos.asLong()) != null) {
            setDirty();
            return true;
        }
        return false;
    }

    /**
     * Snapshot of degraded AND exposed hatches synced to clients (unexposed stay strictly silent).
     */
    public Map<Long, Boolean> snapshotExposed() {
        Map<Long, Boolean> out = new HashMap<>();
        for (Map.Entry<Long, DegradeRecord> e : records.entrySet()) {
            if (e.getValue().degraded() && e.getValue().exposed()) {
                out.put(e.getKey(), Boolean.TRUE);
            }
        }
        return out;
    }
}
