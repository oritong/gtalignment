package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record SyncQuotaPacket(
    double quotaUsed,
    double maxQuota,
    long resetRemainingTicks,
    int windowTotalTicks,
    int activeTierOrdinal,
    boolean billingHold,
    boolean rateLimited,
    boolean sfTimeActive
) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "sync_quota");

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeDouble(quotaUsed);
        buf.writeDouble(maxQuota);
        buf.writeVarLong(Math.max(0L, resetRemainingTicks));
        buf.writeVarInt(Math.max(1, windowTotalTicks));
        buf.writeVarInt(activeTierOrdinal);
        buf.writeBoolean(billingHold);
        buf.writeBoolean(rateLimited);
        buf.writeBoolean(sfTimeActive);
    }

    public static SyncQuotaPacket decode(FriendlyByteBuf buf) {
        return new SyncQuotaPacket(
            buf.readDouble(),
            buf.readDouble(),
            buf.readVarLong(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readBoolean(),
            buf.readBoolean(),
            buf.readBoolean()
        );
    }
}
