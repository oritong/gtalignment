package com.oritong.gtalignment.risk;

import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class PlayerRiskData {
    private static final String ROOT_KEY = GtAlignmentMod.MOD_ID;
    private static final String KEY_RISK_SCORE = "riskScore";
    private static final String KEY_IMMUNITY_TICKS = "normalImmunityTicks";
    private static final String KEY_HAS_SEEN_OPENING = "hasSeenOpeningPopup";

    public static final int MIN_RISK = 0;
    public static final int MAX_RISK = 100;

    private PlayerRiskData() {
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

    public static int getRiskScore(Player player) {
        return clamp(getOrCreateTag(player).getInt(KEY_RISK_SCORE));
    }

    public static void setRiskScore(Player player, int value) {
        getOrCreateTag(player).putInt(KEY_RISK_SCORE, clamp(value));
    }

    public static int getNormalImmunityTicks(Player player) {
        return Math.max(0, getOrCreateTag(player).getInt(KEY_IMMUNITY_TICKS));
    }

    public static void setNormalImmunityTicks(Player player, int ticks) {
        getOrCreateTag(player).putInt(KEY_IMMUNITY_TICKS, Math.max(0, ticks));
    }

    public static boolean hasSeenOpeningPopup(Player player) {
        return getOrCreateTag(player).getBoolean(KEY_HAS_SEEN_OPENING);
    }

    public static void setHasSeenOpeningPopup(Player player, boolean seen) {
        getOrCreateTag(player).putBoolean(KEY_HAS_SEEN_OPENING, seen);
    }

    public static int clamp(int value) {
        return Math.max(MIN_RISK, Math.min(MAX_RISK, value));
    }
}
