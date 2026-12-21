package com.oritong.gtalignment.client;

import com.oritong.chocomocha_core.api.client.ClientHelper;
import com.oritong.gtalignment.client.ui.InstaBanSuspensionScreen;
import com.oritong.gtalignment.client.ui.JumpscareSuspensionScreen;
import com.oritong.gtalignment.client.ui.OpeningSuspensionScreen;
import com.oritong.gtalignment.client.ui.PricingModalScreen;
import com.oritong.gtalignment.network.ShowPopupPacket;
import com.oritong.gtalignment.network.ShowReceiptToastPacket;
import com.oritong.gtalignment.network.SyncQuotaPacket;
import com.oritong.gtalignment.network.SyncTimeInversionPacket;
import com.oritong.gtalignment.time.SanFranciscoTimeState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public final class GtaClientPacketHandler {
    private GtaClientPacketHandler() {
    }

    public static void handleShowPopup(ShowPopupPacket packet) {
        ClientHelper.execute(() -> {
            switch (packet.popupType()) {
                case OPENING -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.screen == null) {
                        OpeningSuspensionScreen.open();
                    } else if (!GtaClientState.isOpeningPopupOpen()) {
                        GtaClientState.queuePendingOpeningPopup();
                    }
                }
                case JUMPSCARE -> {
                    playImpactSound();
                    JumpscareSuspensionScreen.open();
                }
                case PRICING -> PricingModalScreen.open();
                case INSTABAN -> {
                    playImpactSound();
                    InstaBanSuspensionScreen.open(packet.detail());
                }
            }
        });
    }

    private static void playImpactSound() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSoundManager() != null) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ANVIL_LAND, 0.5F, 1.0F));
        }
    }

    public static void handleSyncTimeInversion(SyncTimeInversionPacket packet) {
        ClientHelper.execute(() -> {
            SanFranciscoTimeState.setClientInverted(packet.inverted());
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                mc.level.updateSkyBrightness();
            }
        });
    }

    public static void handleSyncQuota(SyncQuotaPacket packet) {
        ClientHelper.execute(() -> GtaClientQuotaState.update(packet));
    }

    public static void handleShowReceiptToast(ShowReceiptToastPacket packet) {
        ClientHelper.execute(() -> GtaClientQuotaState.showReceipt(packet.invoiceCode()));
    }
}
