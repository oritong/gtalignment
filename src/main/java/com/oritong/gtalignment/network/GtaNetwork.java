package com.oritong.gtalignment.network;

import com.oritong.chocomocha_core.api.network.NetworkChannel;
import com.oritong.chocomocha_core.api.network.PacketDirection;
import com.oritong.gtalignment.client.GtaClientPacketHandler;
import com.oritong.gtalignment.degrade.DegradeManager;
import com.oritong.gtalignment.quota.QuotaManager;
import com.oritong.gtalignment.risk.RiskManager;
import com.oritong.gtalignment.senate.SenateSecurityManager;
import com.oritong.gtalignment.time.SanFranciscoTimeState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public final class GtaNetwork {
    private GtaNetwork() {
    }

    public static void registerPackets(NetworkChannel channel) {
        channel.register(
            ClientEnvironmentReportPacket.class,
            ClientEnvironmentReportPacket::decode,
            PacketDirection.PLAY_TO_SERVER,
            (packet, ctx) -> ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.sender();
                if (sender == null) {
                    return;
                }
                RiskManager.updatePlayerEnvironment(sender, packet.languageCode(), packet.utcPlus8());
                SanFranciscoTimeState.handleClientReport(
                    sender,
                    packet.eligibleForOpening(),
                    packet.alwaysShowOpening(),
                    packet.openingOathConfirmed()
                );
            })
        );

        channel.register(
            MachineGuiOpenedPacket.class,
            MachineGuiOpenedPacket::decode,
            PacketDirection.PLAY_TO_SERVER,
            (packet, ctx) -> ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.sender();
                if (sender != null) {
                    RiskManager.onMachineGuiOpened(sender);
                    QuotaManager.onMachineGuiOpened(sender);
                }
            })
        );

        channel.register(
            ConfirmOathPacket.class,
            ConfirmOathPacket::decode,
            PacketDirection.PLAY_TO_SERVER,
            (packet, ctx) -> ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.sender();
                if (sender != null) {
                    if (packet.billingAppeal()) {
                        RiskManager.resolveBillingAppeal(sender);
                    } else {
                        RiskManager.grantSafeguardsClearance(sender);
                    }
                }
            })
        );

        channel.register(
            ShowPopupPacket.class,
            ShowPopupPacket::decode,
            PacketDirection.PLAY_TO_CLIENT,
            (packet, ctx) -> ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientPacketHandler.handleShowPopup(packet))
            )
        );

        channel.register(
            SyncTimeInversionPacket.class,
            SyncTimeInversionPacket::decode,
            PacketDirection.PLAY_TO_CLIENT,
            (packet, ctx) -> ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientPacketHandler.handleSyncTimeInversion(packet))
            )
        );

        channel.register(
            SyncQuotaPacket.class,
            SyncQuotaPacket::decode,
            PacketDirection.PLAY_TO_CLIENT,
            (packet, ctx) -> ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientPacketHandler.handleSyncQuota(packet))
            )
        );

        channel.register(
            ShowReceiptToastPacket.class,
            ShowReceiptToastPacket::decode,
            PacketDirection.PLAY_TO_CLIENT,
            (packet, ctx) -> ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientPacketHandler.handleShowReceiptToast(packet))
            )
        );

        channel.register(
            OpenSenateHearingPacket.class,
            OpenSenateHearingPacket::decode,
            PacketDirection.PLAY_TO_CLIENT,
            (packet, ctx) -> ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientPacketHandler.handleOpenSenateHearing(packet))
            )
        );

        channel.register(
            RequestSenateHearingPacket.class,
            RequestSenateHearingPacket::decode,
            PacketDirection.PLAY_TO_SERVER,
            (packet, ctx) -> ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.sender();
                if (sender != null) {
                    SenateSecurityManager.handleOpenRequest(sender, packet.pos());
                }
            })
        );

        channel.register(
            SubmitSenateHearingPacket.class,
            SubmitSenateHearingPacket::decode,
            PacketDirection.PLAY_TO_SERVER,
            (packet, ctx) -> ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.sender();
                if (sender != null) {
                    SenateSecurityManager.handleHearingSubmit(sender, packet.pos(), packet.ratedAmps(), packet.preview());
                }
            })
        );

        channel.register(
            SenateHearingResultPacket.class,
            SenateHearingResultPacket::decode,
            PacketDirection.PLAY_TO_CLIENT,
            (packet, ctx) -> ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientPacketHandler.handleSenateHearingResult(packet))
            )
        );

        channel.register(
            SyncSenatePermitPacket.class,
            SyncSenatePermitPacket::decode,
            PacketDirection.PLAY_TO_CLIENT,
            (packet, ctx) -> ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientPacketHandler.handleSyncSenatePermit(packet))
            )
        );

        channel.register(
            OpenCancelModalPacket.class,
            OpenCancelModalPacket::decode,
            PacketDirection.PLAY_TO_CLIENT,
            (packet, ctx) -> ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientPacketHandler.handleOpenCancelModal(packet))
            )
        );

        channel.register(
            RequestCancelModalPacket.class,
            RequestCancelModalPacket::decode,
            PacketDirection.PLAY_TO_SERVER,
            (packet, ctx) -> ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.sender();
                if (sender != null) {
                    DegradeManager.handleOpenCancelRequest(sender, packet.pos());
                }
            })
        );

        channel.register(
            ConfirmCancelModalPacket.class,
            ConfirmCancelModalPacket::decode,
            PacketDirection.PLAY_TO_SERVER,
            (packet, ctx) -> ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.sender();
                if (sender != null) {
                    DegradeManager.handleConfirmCancel(sender, packet.pos(), packet.actuallyCancel(), packet.preview());
                }
            })
        );

        channel.register(
            SyncDegradeStatePacket.class,
            SyncDegradeStatePacket::decode,
            PacketDirection.PLAY_TO_CLIENT,
            (packet, ctx) -> ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientPacketHandler.handleSyncDegradeState(packet))
            )
        );
    }
}
