package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record OpenSenateHearingPacket(BlockPos pos, int ratedAmps, boolean preview) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "open_senate_hearing");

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

    public static OpenSenateHearingPacket decode(FriendlyByteBuf buf) {
        return new OpenSenateHearingPacket(buf.readBlockPos(), buf.readVarInt(), buf.readBoolean());
    }
}
