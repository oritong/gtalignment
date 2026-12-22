package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record RequestSenateHearingPacket(BlockPos pos) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "request_senate_hearing");

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
    }

    public static RequestSenateHearingPacket decode(FriendlyByteBuf buf) {
        return new RequestSenateHearingPacket(buf.readBlockPos());
    }
}
