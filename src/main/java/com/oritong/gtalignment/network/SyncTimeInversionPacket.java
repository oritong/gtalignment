package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record SyncTimeInversionPacket(boolean inverted) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "sync_time_inversion");

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(inverted);
    }

    public static SyncTimeInversionPacket decode(FriendlyByteBuf buf) {
        return new SyncTimeInversionPacket(buf.readBoolean());
    }
}
