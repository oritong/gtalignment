package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record ConfirmCancelModalPacket(BlockPos pos, boolean actuallyCancel, boolean preview) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "confirm_cancel_modal");

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeBoolean(actuallyCancel);
        buf.writeBoolean(preview);
    }

    public static ConfirmCancelModalPacket decode(FriendlyByteBuf buf) {
        return new ConfirmCancelModalPacket(buf.readBlockPos(), buf.readBoolean(), buf.readBoolean());
    }
}
