package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record SenateHearingResultPacket(BlockPos pos, Status status, String permitId) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "senate_hearing_result");

    public enum Status {
        APPROVED,
        LOBBY_APPROVED,
        REJECTED
    }

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeEnum(status);
        buf.writeUtf(permitId == null ? "" : permitId, 32);
    }

    public static SenateHearingResultPacket decode(FriendlyByteBuf buf) {
        return new SenateHearingResultPacket(
            buf.readBlockPos(),
            buf.readEnum(Status.class),
            buf.readUtf(32)
        );
    }
}
