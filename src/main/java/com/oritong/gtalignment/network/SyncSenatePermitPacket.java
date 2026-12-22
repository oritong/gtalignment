package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public record SyncSenatePermitPacket(
    boolean fullSync,
    Map<Long, String> permits,
    long singlePos,
    boolean singleApproved,
    String singlePermitId
) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "sync_senate_permit");

    public static SyncSenatePermitPacket fullSync(Map<Long, String> permits) {
        return new SyncSenatePermitPacket(true, new HashMap<>(permits), 0L, false, "");
    }

    public static SyncSenatePermitPacket single(long pos, boolean approved, String permitId) {
        return new SyncSenatePermitPacket(false, Map.of(), pos, approved, permitId == null ? "" : permitId);
    }

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(fullSync);
        if (fullSync) {
            buf.writeVarInt(permits.size());
            for (Map.Entry<Long, String> e : permits.entrySet()) {
                buf.writeLong(e.getKey());
                buf.writeUtf(e.getValue() == null ? "" : e.getValue(), 32);
            }
        } else {
            buf.writeLong(singlePos);
            buf.writeBoolean(singleApproved);
            buf.writeUtf(singlePermitId == null ? "" : singlePermitId, 32);
        }
    }

    public static SyncSenatePermitPacket decode(FriendlyByteBuf buf) {
        boolean fullSync = buf.readBoolean();
        if (fullSync) {
            int count = buf.readVarInt();
            Map<Long, String> map = new HashMap<>(Math.max(16, count));
            for (int i = 0; i < count; i++) {
                long pos = buf.readLong();
                String permit = buf.readUtf(32);
                map.put(pos, permit);
            }
            return new SyncSenatePermitPacket(true, map, 0L, false, "");
        }
        return new SyncSenatePermitPacket(false, Map.of(), buf.readLong(), buf.readBoolean(), buf.readUtf(32));
    }
}
