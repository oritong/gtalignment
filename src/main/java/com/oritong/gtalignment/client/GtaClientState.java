package com.oritong.gtalignment.client;

import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.network.ClientEnvironmentReportPacket;

public final class GtaClientState {
    private static String lastReportedLanguage = null;
    private static boolean lastReportedUtcPlus8 = false;
    private static boolean openingPopupCheckedThisSession = false;
    private static boolean openingPopupOpen = false;
    private static boolean jumpscarePopupOpen = false;
    private static boolean pendingOpeningPopupDisplay = false;
    private static int languagePollTicker = 0;

    private GtaClientState() {
    }

    public static void resetSession() {
        lastReportedLanguage = null;
        lastReportedUtcPlus8 = false;
        openingPopupCheckedThisSession = false;
        openingPopupOpen = false;
        jumpscarePopupOpen = false;
        pendingOpeningPopupDisplay = false;
        languagePollTicker = 0;
    }

    public static boolean isOpeningPopupOpen() {
        return openingPopupOpen;
    }

    public static void setOpeningPopupOpen(boolean open) {
        openingPopupOpen = open;
    }

    public static boolean isJumpscarePopupOpen() {
        return jumpscarePopupOpen;
    }

    public static void setJumpscarePopupOpen(boolean open) {
        jumpscarePopupOpen = open;
    }

    public static void queuePendingOpeningPopup() {
        pendingOpeningPopupDisplay = true;
    }

    public static boolean consumePendingOpeningPopup() {
        if (!pendingOpeningPopupDisplay) {
            return false;
        }
        pendingOpeningPopupDisplay = false;
        return true;
    }

    public static void onClientJoinedWorld() {
        openingPopupCheckedThisSession = false;
        pendingOpeningPopupDisplay = false;
        GtaConfig config = GtaConfigManager.get();
        String lang = ClientEnvironmentDetector.currentLanguageCode();
        boolean utcPlus8 = ClientEnvironmentDetector.isUtcPlus8Timezone();

        // Eligibility is computed locally; whether this player has already completed the
        // opening ceremony in the current world/server is decided server-side via persisted NBT.
        boolean eligibleForOpening = config.enabled
            && config.enableOpeningPopup
            && ClientEnvironmentDetector.isZhCn()
            && utcPlus8;

        openingPopupCheckedThisSession = true;
        lastReportedLanguage = lang;
        lastReportedUtcPlus8 = utcPlus8;

        GtAlignmentMod.network().sendToServer(new ClientEnvironmentReportPacket(
            lang,
            utcPlus8,
            eligibleForOpening,
            config.alwaysShowOpeningPopup,
            false
        ));
    }

    public static void tickLanguagePoll() {
        languagePollTicker++;
        if (languagePollTicker < 20) {
            return;
        }
        languagePollTicker = 0;

        if (!openingPopupCheckedThisSession) {
            return;
        }

        String currentLang = ClientEnvironmentDetector.currentLanguageCode();
        boolean currentUtcPlus8 = ClientEnvironmentDetector.isUtcPlus8Timezone();
        if (!currentLang.equals(lastReportedLanguage) || currentUtcPlus8 != lastReportedUtcPlus8) {
            lastReportedLanguage = currentLang;
            lastReportedUtcPlus8 = currentUtcPlus8;
            GtAlignmentMod.network().sendToServer(new ClientEnvironmentReportPacket(
                currentLang,
                currentUtcPlus8,
                false,
                false,
                false
            ));
        }
    }

    public static void reportAfterOpeningOath() {
        String currentLang = ClientEnvironmentDetector.currentLanguageCode();
        boolean currentUtcPlus8 = ClientEnvironmentDetector.isUtcPlus8Timezone();
        lastReportedLanguage = currentLang;
        lastReportedUtcPlus8 = currentUtcPlus8;
        GtAlignmentMod.network().sendToServer(new ClientEnvironmentReportPacket(
            currentLang,
            currentUtcPlus8,
            false,
            false,
            true
        ));
    }
}
