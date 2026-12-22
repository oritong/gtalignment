package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public record SyncDegradeStatePacket(
    boolean fullSync,
    Map<Long, Boolean> exposedPositions,
    long singlePos,
    boolean singleExposed
) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "sync_degrade_state");

    public static SyncDegradeStatePacket fullSync(Map<Long, Boolean> exposed) {
        return new SyncDegradeStatePacket(true, new HashMap<>(exposed), 0L, false);
    }

    public static SyncDegradeStatePacket single(long pos, boolean exposed) {
        return new SyncDegradeStatePacket(false, Map.of(), pos, exposed);
    }

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(fullSync);
        if (fullSync) {
            buf.writeVarInt(exposedPositions.size());
            for (Long pos : exposedPositions.keySet()) {
                buf.writeLong(pos);
            }
        } else {
            buf.writeLong(singlePos);
            buf.writeBoolean(singleExposed);
        }
    }

    public static SyncDegradeStatePacket decode(FriendlyByteBuf buf) {
        boolean full = buf.readBoolean();
        if (full) {
            int count = buf.readVarInt();
            Map<Long, Boolean> map = new HashMap<>(Math.max(16, count));
            for (int i = 0; i < count; i++) {
                map.put(buf.readLong(), Boolean.TRUE);
            }
            return new SyncDegradeStatePacket(true, map, 0L, false);
        }
        return new SyncDegradeStatePacket(false, Map.of(), buf.readLong(), buf.readBoolean());
    }
}
