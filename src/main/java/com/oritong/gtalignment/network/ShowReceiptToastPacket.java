package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record ShowReceiptToastPacket(String invoiceCode) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "show_receipt_toast");

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(invoiceCode == null ? "INV-GTA-0000" : invoiceCode, 32);
    }

    public static ShowReceiptToastPacket decode(FriendlyByteBuf buf) {
        return new ShowReceiptToastPacket(buf.readUtf(32));
    }
}
