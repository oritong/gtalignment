package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record SubmitSenateHearingPacket(BlockPos pos, int ratedAmps, boolean preview) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "submit_senate_hearing");

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeVarInt(ratedAmps);
        buf.writeBoolean(preview);
    }

    public static SubmitSenateHearingPacket decode(FriendlyByteBuf buf) {
        return new SubmitSenateHearingPacket(buf.readBlockPos(), buf.readVarInt(), buf.readBoolean());
    }
}
