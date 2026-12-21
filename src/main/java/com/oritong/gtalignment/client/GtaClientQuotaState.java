package com.oritong.gtalignment.client;

import com.oritong.gtalignment.network.SyncQuotaPacket;
import com.oritong.gtalignment.quota.SubscriptionTier;

public final class GtaClientQuotaState {
    private static double quotaUsed = 0.0D;
    private static double maxQuota = 500.0D;
    private static long resetRemainingTicks = 12000L;
    private static int windowTotalTicks = 12000;
    private static SubscriptionTier activeTier = SubscriptionTier.FREE;
    private static boolean billingHold = false;
    private static boolean rateLimited = false;
    private static boolean sfTimeActive = false;
    private static boolean synced = false;

    private static String receiptInvoiceCode = null;
    private static long receiptShownAtNanos = 0L;

    private GtaClientQuotaState() {
    }

    public static void reset() {
        quotaUsed = 0.0D;
        maxQuota = 500.0D;
        resetRemainingTicks = 12000L;
        windowTotalTicks = 12000;
        activeTier = SubscriptionTier.FREE;
        billingHold = false;
        rateLimited = false;
        sfTimeActive = false;
        synced = false;
        receiptInvoiceCode = null;
        receiptShownAtNanos = 0L;
    }

    public static void update(SyncQuotaPacket packet) {
        quotaUsed = packet.quotaUsed();
        maxQuota = Math.max(1.0D, packet.maxQuota());
        resetRemainingTicks = Math.max(0L, packet.resetRemainingTicks());
        windowTotalTicks = Math.max(1, packet.windowTotalTicks());
        activeTier = SubscriptionTier.fromOrdinalSafe(packet.activeTierOrdinal());
        billingHold = packet.billingHold();
        rateLimited = packet.rateLimited();
        sfTimeActive = packet.sfTimeActive();
        synced = true;
    }

    public static void showReceipt(String invoiceCode) {
        receiptInvoiceCode = invoiceCode;
        receiptShownAtNanos = System.nanoTime();
    }

    public static String activeReceiptCode() {
        if (receiptInvoiceCode == null) {
            return null;
        }
        long elapsed = System.nanoTime() - receiptShownAtNanos;
        if (elapsed > 4_000_000_000L) {
            receiptInvoiceCode = null;
            return null;
        }
        return receiptInvoiceCode;
    }

    public static float receiptElapsedSeconds() {
        return Math.max(0.0F, (System.nanoTime() - receiptShownAtNanos) / 1_000_000_000.0F);
    }

    public static double quotaUsed() {
        return quotaUsed;
    }

    public static double maxQuota() {
        return maxQuota;
    }

    public static double usageRatio() {
        return Math.max(0.0D, Math.min(1.0D, quotaUsed / Math.max(1.0D, maxQuota)));
    }

    public static long resetRemainingTicks() {
        return resetRemainingTicks;
    }

    public static int windowTotalTicks() {
        return windowTotalTicks;
    }

    public static SubscriptionTier activeTier() {
        return activeTier;
    }

    public static boolean isBillingHold() {
        return billingHold;
    }

    public static boolean isRateLimited() {
        return rateLimited;
    }

    public static boolean isSfTimeActive() {
        return sfTimeActive;
    }

    public static boolean isSynced() {
        return synced;
    }
}
