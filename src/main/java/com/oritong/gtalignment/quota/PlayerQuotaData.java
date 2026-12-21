package com.oritong.gtalignment.quota;

import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class PlayerQuotaData {
    private static final String ROOT_KEY = GtAlignmentMod.MOD_ID;
    private static final String KEY_QUOTA_USED = "quotaUsed";
    private static final String KEY_RESET_END_GAME_TIME = "quotaResetEndGameTime";
    private static final String KEY_EVER_HIT_429 = "hasEverHit429";
    private static final String KEY_EVER_PAID_OVERAGE = "hasEverPaidOverage";
    private static final String KEY_MAX20X_BILLING_HOLD = "max20xBillingHold";
    private static final String KEY_MAX20X_TRIGGERED_INSTABAN = "max20xTriggeredInstaBan";
    private static final String KEY_OPUS_WARNED = "opusWarnedThisWindow";

    private PlayerQuotaData() {
    }

    private static CompoundTag getOrCreateTag(Player player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!player.getPersistentData().contains(Player.PERSISTED_NBT_TAG)) {
            player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        }
        CompoundTag root = persisted.getCompound(ROOT_KEY);
        if (!persisted.contains(ROOT_KEY)) {
            persisted.put(ROOT_KEY, root);
        }
        return root;
    }

    public static double getQuotaUsed(Player player) {
        return Math.max(0.0D, getOrCreateTag(player).getDouble(KEY_QUOTA_USED));
    }

    public static void setQuotaUsed(Player player, double used) {
        getOrCreateTag(player).putDouble(KEY_QUOTA_USED, Math.max(0.0D, used));
    }

    public static long getResetEndGameTime(Player player) {
        return getOrCreateTag(player).getLong(KEY_RESET_END_GAME_TIME);
    }

    public static void setResetEndGameTime(Player player, long gameTime) {
        getOrCreateTag(player).putLong(KEY_RESET_END_GAME_TIME, Math.max(0L, gameTime));
    }

    public static boolean hasEverHit429(Player player) {
        return getOrCreateTag(player).getBoolean(KEY_EVER_HIT_429);
    }

    public static void setHasEverHit429(Player player, boolean value) {
        getOrCreateTag(player).putBoolean(KEY_EVER_HIT_429, value);
    }

    public static boolean hasEverPaidOverage(Player player) {
        return getOrCreateTag(player).getBoolean(KEY_EVER_PAID_OVERAGE);
    }

    public static void setHasEverPaidOverage(Player player, boolean value) {
        getOrCreateTag(player).putBoolean(KEY_EVER_PAID_OVERAGE, value);
    }

    public static boolean isMax20xBillingHold(Player player) {
        return getOrCreateTag(player).getBoolean(KEY_MAX20X_BILLING_HOLD);
    }

    public static void setMax20xBillingHold(Player player, boolean value) {
        getOrCreateTag(player).putBoolean(KEY_MAX20X_BILLING_HOLD, value);
    }

    public static boolean hasMax20xTriggeredInstaBan(Player player) {
        return getOrCreateTag(player).getBoolean(KEY_MAX20X_TRIGGERED_INSTABAN);
    }

    public static void setMax20xTriggeredInstaBan(Player player, boolean value) {
        getOrCreateTag(player).putBoolean(KEY_MAX20X_TRIGGERED_INSTABAN, value);
    }

    public static boolean isOpusWarnedThisWindow(Player player) {
        return getOrCreateTag(player).getBoolean(KEY_OPUS_WARNED);
    }

    public static void setOpusWarnedThisWindow(Player player, boolean value) {
        getOrCreateTag(player).putBoolean(KEY_OPUS_WARNED, value);
    }
}
