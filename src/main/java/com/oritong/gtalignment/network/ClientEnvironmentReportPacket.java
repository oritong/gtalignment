package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record ClientEnvironmentReportPacket(
    String languageCode,
    boolean utcPlus8,
    boolean eligibleForOpening,
    boolean alwaysShowOpening,
    boolean openingOathConfirmed
) implements NetworkPacket {
    public static final ResourceLocation ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "client_env_report");

    @Override
    public ResourceLocation typeId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(languageCode == null ? "" : languageCode, 64);
        buf.writeBoolean(utcPlus8);
        buf.writeBoolean(eligibleForOpening);
        buf.writeBoolean(alwaysShowOpening);
        buf.writeBoolean(openingOathConfirmed);
    }

    public static ClientEnvironmentReportPacket decode(FriendlyByteBuf buf) {
        return new ClientEnvironmentReportPacket(
            buf.readUtf(64),
            buf.readBoolean(),
            buf.readBoolean(),
            buf.readBoolean(),
            buf.readBoolean()
        );
    }
}
