package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record ShowPopupPacket(PopupType popupType, String detail) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "show_popup");

    public enum PopupType {
        OPENING,
        JUMPSCARE,
        PRICING,
        INSTABAN
    }

    public ShowPopupPacket(PopupType popupType) {
        this(popupType, "");
    }

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(popupType);
        buf.writeUtf(detail == null ? "" : detail, 64);
    }

    public static ShowPopupPacket decode(FriendlyByteBuf buf) {
        return new ShowPopupPacket(buf.readEnum(PopupType.class), buf.readUtf(64));
    }
}
