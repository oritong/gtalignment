package com.oritong.gtalignment.senate;

import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public final class SenateSecuritySavedData extends SavedData {
    private static final String DATA_NAME = GtAlignmentMod.MOD_ID + "_senate_permits";
    private static final String KEY_ENTRIES = "entries";
    private static final String KEY_POS = "pos";
    private static final String KEY_APPROVED = "approved";
    private static final String KEY_PERMIT = "permitId";
    private static final String KEY_REJECTS = "rejectCount";
    private static final String CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private final Map<Long, SenatePermitRecord> records = new HashMap<>();

    public static SenateSecuritySavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            SenateSecuritySavedData::load,
            SenateSecuritySavedData::new,
            DATA_NAME
        );
    }

    public static SenateSecuritySavedData load(CompoundTag tag) {
        SenateSecuritySavedData data = new SenateSecuritySavedData();
        ListTag list = tag.getList(KEY_ENTRIES, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            long pos = entry.getLong(KEY_POS);
            boolean approved = entry.getBoolean(KEY_APPROVED);
            String permitId = entry.getString(KEY_PERMIT);
            int rejectCount = Math.max(0, entry.getInt(KEY_REJECTS));
            if (approved || rejectCount > 0 || !permitId.isEmpty()) {
                data.records.put(pos, new SenatePermitRecord(approved, permitId, rejectCount));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<Long, SenatePermitRecord> e : records.entrySet()) {
            SenatePermitRecord r = e.getValue();
            if (!r.approved() && r.rejectCount() <= 0 && r.permitId().isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putLong(KEY_POS, e.getKey());
            entry.putBoolean(KEY_APPROVED, r.approved());
            entry.putString(KEY_PERMIT, r.permitId());
            entry.putInt(KEY_REJECTS, r.rejectCount());
            list.add(entry);
        }
        tag.put(KEY_ENTRIES, list);
        return tag;
    }

    public SenatePermitRecord getRecord(BlockPos pos) {
        return records.getOrDefault(pos.asLong(), SenatePermitRecord.empty());
    }

    public boolean isApproved(BlockPos pos) {
        return getRecord(pos).approved();
    }

    public String getPermitId(BlockPos pos) {
        return getRecord(pos).permitId();
    }

    public int getRejectCount(BlockPos pos) {
        return getRecord(pos).rejectCount();
    }

    public String approve(BlockPos pos, RandomSource random) {
        SenatePermitRecord existing = getRecord(pos);
        String permit = existing.permitId().isEmpty() ? generatePermitId(random) : existing.permitId();
        records.put(pos.asLong(), new SenatePermitRecord(true, permit, existing.rejectCount()));
        setDirty();
        return permit;
    }

    public void revoke(BlockPos pos) {
        if (records.remove(pos.asLong()) != null) {
            setDirty();
        }
    }

    public int incrementRejectCount(BlockPos pos) {
        SenatePermitRecord existing = getRecord(pos);
        int next = existing.rejectCount() + 1;
        records.put(pos.asLong(), new SenatePermitRecord(existing.approved(), existing.permitId(), next));
        setDirty();
        return next;
    }

    public boolean remove(BlockPos pos) {
        if (records.remove(pos.asLong()) != null) {
            setDirty();
            return true;
        }
        return false;
    }

    public Map<Long, String> snapshotApproved() {
        Map<Long, String> out = new HashMap<>();
        for (Map.Entry<Long, SenatePermitRecord> e : records.entrySet()) {
            if (e.getValue().approved()) {
                out.put(e.getKey(), e.getValue().permitId());
            }
        }
        return out;
    }

    public static String generatePermitId(RandomSource random) {
        StringBuilder sb = new StringBuilder(11);
        sb.append("NS-16A-");
        for (int i = 0; i < 4; i++) {
            sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
