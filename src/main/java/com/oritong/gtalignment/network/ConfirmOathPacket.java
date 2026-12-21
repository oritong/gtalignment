package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record ConfirmOathPacket(boolean billingAppeal) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "confirm_oath");

    public ConfirmOathPacket() {
        this(false);
    }

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(billingAppeal);
    }

    public static ConfirmOathPacket decode(FriendlyByteBuf buf) {
        return new ConfirmOathPacket(buf.readBoolean());
    }
}
