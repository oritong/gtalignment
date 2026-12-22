package com.oritong.gtalignment.quota;

import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.effect.GtaEffects;
import com.oritong.gtalignment.item.GtaItems;
import com.oritong.gtalignment.network.ShowPopupPacket;
import com.oritong.gtalignment.network.ShowReceiptToastPacket;
import com.oritong.gtalignment.network.SyncQuotaPacket;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import com.oritong.gtalignment.risk.PlayerRiskData;
import com.oritong.gtalignment.risk.RiskManager;
import com.oritong.gtalignment.time.SanFranciscoTimeState;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class QuotaManager {
    private static final double FALLBACK_OWNER_RADIUS = 24.0D;
    private static final long RETRY_429_RISK_THROTTLE_TICKS = 200L; // 10 seconds
    private static final String INVOICE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private static final Map<MachineKey, UUID> MACHINE_OWNERS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_429_RETRY_TICK = new ConcurrentHashMap<>();

    private record MachineKey(ResourceKey<Level> dimension, long posLong) {
    }

    private QuotaManager() {
    }

    public static void clearDimensionOwners(ResourceKey<Level> dimension) {
        MACHINE_OWNERS.keySet().removeIf(key -> key.dimension().equals(dimension));
    }

    public static void clearPlayerSession(UUID playerId) {
        LAST_429_RETRY_TICK.remove(playerId);
    }

    public static void recordMachineOwner(Level level, BlockPos pos, UUID ownerId) {
        if (level == null || pos == null || ownerId == null || level.isClientSide) {
            return;
        }
        MACHINE_OWNERS.put(new MachineKey(level.dimension(), pos.asLong()), ownerId);
    }

    public static UUID getMachineOwnerId(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return null;
        }
        return MACHINE_OWNERS.get(new MachineKey(level.dimension(), pos.asLong()));
    }

    public static ServerPlayer resolveMachinePlayer(ServerLevel level, BlockPos pos) {
        UUID ownerId = MACHINE_OWNERS.get(new MachineKey(level.dimension(), pos.asLong()));
        if (ownerId != null) {
            ServerPlayer owner = level.getServer().getPlayerList().getPlayer(ownerId);
            if (owner != null && owner.level().dimension().equals(level.dimension())) {
                return owner;
            }
        }
        double radiusSq = FALLBACK_OWNER_RADIUS * FALLBACK_OWNER_RADIUS;
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.5D;
        double cz = pos.getZ() + 0.5D;
        ServerPlayer nearest = null;
        double bestDistSq = radiusSq;
        for (ServerPlayer player : level.players()) {
            double distSq = player.distanceToSqr(cx, cy, cz);
            if (distSq <= bestDistSq) {
                bestDistSq = distSq;
                nearest = player;
            }
        }
        return nearest;
    }

    public static SubscriptionTier findHighestInventoryTier(ServerPlayer player, boolean includeFrozen) {
        boolean hasPro = false;
        boolean hasMax5x = false;
        boolean hasMax20x = false;

        Item pro = GtaItems.proChip();
        Item max5x = GtaItems.max5xChip();
        Item max20x = GtaItems.max20xChip();
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(max20x)) {
                hasMax20x = true;
            } else if (stack.is(max5x)) {
                hasMax5x = true;
            } else if (stack.is(pro)) {
                hasPro = true;
            }
        }

        boolean hold = !includeFrozen && PlayerQuotaData.isMax20xBillingHold(player);
        if (hasMax20x && !hold) {
            return SubscriptionTier.MAX_20X;
        }
        if (hasMax5x && !hold) {
            return SubscriptionTier.MAX_5X;
        }
        if (hasPro) {
            return SubscriptionTier.PRO;
        }
        return SubscriptionTier.FREE;
    }

    public static SubscriptionTier getEffectiveTier(ServerPlayer player) {
        return findHighestInventoryTier(player, false);
    }

    public static SubscriptionTier findHighestFlaggedChipInInventory(ServerPlayer player) {
        SubscriptionTier highest = findHighestInventoryTier(player, true);
        return highest.requiresAntiFraudCheck() ? highest : null;
    }

    public static double getMaxQuota(ServerPlayer player) {
        GtaConfig config = GtaConfigManager.get();
        return config.quotaBaseMax * getEffectiveTier(player).maxMultiplier();
    }

    public static int getEffectiveWindowTicks(ServerPlayer player) {
        GtaConfig config = GtaConfigManager.get();
        double divisor = getEffectiveTier(player).recoveryMultiplier();
        return Math.max(200, (int) Math.round(config.quotaWindowRealTicks / divisor));
    }

    public static boolean isRateLimited(ServerPlayer player) {
        if (!GtaConfigManager.get().quotaEnabled) {
            return false;
        }
        return PlayerQuotaData.getQuotaUsed(player) >= getMaxQuota(player) - 1.0E-6D;
    }

    public static void ensureWindowInitialized(ServerPlayer player) {
        long now = player.level().getGameTime();
        long end = PlayerQuotaData.getResetEndGameTime(player);
        int windowTicks = getEffectiveWindowTicks(player);
        if (end <= 0L) {
            PlayerQuotaData.setResetEndGameTime(player, now + windowTicks);
            return;
        }
        if (now >= end) {
            resetWindow(player, now, windowTicks);
            return;
        }
        // If player upgraded to a faster-recovery tier, clamp remaining window time.
        if (end - now > windowTicks) {
            PlayerQuotaData.setResetEndGameTime(player, now + windowTicks);
        }
    }

    private static void resetWindow(ServerPlayer player, long now, int windowTicks) {
        PlayerQuotaData.setQuotaUsed(player, 0.0D);
        PlayerQuotaData.setOpusWarnedThisWindow(player, false);
        PlayerQuotaData.setResetEndGameTime(player, now + windowTicks);
    }

    public static void tickPlayerQuota(ServerPlayer player) {
        ensureWindowInitialized(player);
        if (player.tickCount % 40 == 0 && PlayerQuotaData.isMax20xBillingHold(player)) {
            tryAutoThawBillingHold(player);
        }
        if (player.tickCount % 20 == 0) {
            syncToPlayer(player);
        }
    }

    public static void tryAutoThawBillingHold(ServerPlayer player) {
        if (!PlayerQuotaData.isMax20xBillingHold(player)) {
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        int playTimeTicks = player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
        boolean mature = playTimeTicks >= config.max20xMinPlayTimeTicks;
        boolean hasBillingHistory = PlayerQuotaData.hasEverHit429(player) || PlayerQuotaData.hasEverPaidOverage(player);
        if (mature && hasBillingHistory) {
            thawBillingHold(player);
        }
    }

    public static void thawBillingHold(ServerPlayer player) {
        if (!PlayerQuotaData.isMax20xBillingHold(player)) {
            return;
        }
        PlayerQuotaData.setMax20xBillingHold(player, false);
        syncToPlayer(player);
        player.sendSystemMessage(Component.empty()
            .append(RefusalMessenger.prefix())
            .append(Component.translatable("message.gtalignment.max20x_thawed")
                .withStyle(ChatFormatting.GREEN)));
    }

    public static void consumeQuotaForRecipeTick(ServerPlayer player, int recipeTier, double coverDrainMultiplier) {
        GtaConfig config = GtaConfigManager.get();
        if (!config.quotaEnabled || player == null || coverDrainMultiplier <= 0.0D) {
            return;
        }
        ensureWindowInitialized(player);

        double costPerSecond;
        boolean isOpus = false;
        if (recipeTier <= 2) {
            costPerSecond = config.quotaDrainHaiku; // ULV-MV (Haiku)
        } else if (recipeTier <= 5) {
            costPerSecond = config.quotaDrainSonnet; // HV-IV (Sonnet)
        } else {
            costPerSecond = config.quotaDrainOpus; // LuV-UHV+ (Opus)
            isOpus = true;
        }
        costPerSecond *= coverDrainMultiplier;
        if (costPerSecond <= 0.0D) {
            return;
        }

        double maxQuota = getMaxQuota(player);
        double prev = PlayerQuotaData.getQuotaUsed(player);
        double next = Math.min(maxQuota, prev + (costPerSecond / 20.0D));
        PlayerQuotaData.setQuotaUsed(player, next);

        if (isOpus && !PlayerQuotaData.isOpusWarnedThisWindow(player)
            && next >= maxQuota * config.quotaOpusWarningRatio && next < maxQuota) {
            PlayerQuotaData.setOpusWarnedThisWindow(player, true);
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.quota_opus_warning")
                    .withStyle(ChatFormatting.GOLD)));
        }

        if (next >= maxQuota - 1.0E-6D && prev < maxQuota - 1.0E-6D) {
            PlayerQuotaData.setHasEverHit429(player, true);
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.quota_429_hit")
                    .withStyle(ChatFormatting.RED)));
            syncToPlayer(player);
        }
    }

    /**
     * Attempts to deduct a fixed quota amount immediately (e.g. for Fingerprint Probe actions).
     * Returns false if the player is already rate-limited (HTTP 429).
     */
    public static boolean consumeExactQuota(ServerPlayer player, double amount) {
        GtaConfig config = GtaConfigManager.get();
        if (!config.quotaEnabled || player == null || amount <= 0.0D) {
            return true;
        }
        ensureWindowInitialized(player);
        if (isRateLimited(player)) {
            return false;
        }
        double maxQuota = getMaxQuota(player);
        double prev = PlayerQuotaData.getQuotaUsed(player);
        double next = Math.min(maxQuota, prev + amount);
        PlayerQuotaData.setQuotaUsed(player, next);
        if (next >= maxQuota - 1.0E-6D && prev < maxQuota - 1.0E-6D) {
            PlayerQuotaData.setHasEverHit429(player, true);
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.quota_429_hit")
                    .withStyle(ChatFormatting.RED)));
        }
        syncToPlayer(player);
        return true;
    }

    public static void redeemOverageBill(ServerPlayer player) {
        long now = player.level().getGameTime();
        int windowTicks = getEffectiveWindowTicks(player);
        resetWindow(player, now, windowTicks);
        PlayerQuotaData.setHasEverPaidOverage(player, true);
        syncToPlayer(player);

        StringBuilder code = new StringBuilder("INV-GTA-");
        for (int i = 0; i < 4; i++) {
            code.append(INVOICE_CHARS.charAt(player.getRandom().nextInt(INVOICE_CHARS.length())));
        }
        GtAlignmentMod.network().sendToPlayer(player, new ShowReceiptToastPacket(code.toString()));
    }

    public static void onMachineGuiOpened(ServerPlayer player) {
        GtaConfig config = GtaConfigManager.get();
        if (!config.quotaEnabled || !isRateLimited(player)) {
            return;
        }
        long now = player.level().getGameTime();
        Long last = LAST_429_RETRY_TICK.get(player.getUUID());
        if (last != null && now - last < RETRY_429_RISK_THROTTLE_TICKS) {
            return;
        }
        LAST_429_RETRY_TICK.put(player.getUUID(), now);

        if (config.quota429RetryRiskWeight > 0) {
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.quota_429_retry_warning")
                    .withStyle(ChatFormatting.YELLOW)));
            RiskManager.addRisk(player, config.quota429RetryRiskWeight);
        }
    }

    /**
     * Checks whether the player triggered the anti-carding trap for Max 5x or Max 20x chips.
     * PRO chips are intentionally exempt from anti-fraud checks.
     */
    public static boolean checkTierAntiCarding(ServerPlayer player, SubscriptionTier tier) {
        if (player == null || tier == null || !tier.requiresAntiFraudCheck()) {
            return false;
        }
        if (PlayerQuotaData.isMax20xBillingHold(player)) {
            return true;
        }
        GtaConfig config = GtaConfigManager.get();
        if (!config.max20xAntiFraudEnabled) {
            return false;
        }

        int playTimeTicks = player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
        boolean tooYoung = playTimeTicks < config.max20xMinPlayTimeTicks;
        boolean zeroHistory = !PlayerQuotaData.hasEverHit429(player) && !PlayerQuotaData.hasEverPaidOverage(player);

        boolean anomaly = config.max20xRequireAnyAnomaly
            ? (tooYoung || zeroHistory)
            : (tooYoung && zeroHistory);

        if (!anomaly) {
            return false;
        }

        // Anti-carding strips and bypasses Module 1's "Cleared by Safeguards" immunity buff.
        player.removeEffect(GtaEffects.clearedBySafeguards());
        PlayerRiskData.setNormalImmunityTicks(player, 0);
        PlayerQuotaData.setMax20xBillingHold(player, true);
        PlayerRiskData.setRiskScore(player, PlayerRiskData.MAX_RISK);
        syncToPlayer(player);

        if (!PlayerQuotaData.hasMax20xTriggeredInstaBan(player)) {
            PlayerQuotaData.setMax20xTriggeredInstaBan(player, true);
            GtAlignmentMod.network().sendToPlayer(
                player,
                new ShowPopupPacket(ShowPopupPacket.PopupType.INSTABAN, tier.name())
            );
        }
        return true;
    }

    public static void setQuotaPercentAdmin(ServerPlayer player, double percent) {
        ensureWindowInitialized(player);
        double clampedPct = Math.max(0.0D, Math.min(100.0D, percent));
        double max = getMaxQuota(player);
        double target = max * (clampedPct / 100.0D);
        PlayerQuotaData.setQuotaUsed(player, target);
        if (clampedPct >= 100.0D - 1.0E-6D) {
            PlayerQuotaData.setHasEverHit429(player, true);
        }
        syncToPlayer(player);
    }

    public static void resetQuotaAdmin(ServerPlayer player) {
        resetWindow(player, player.level().getGameTime(), getEffectiveWindowTicks(player));
        syncToPlayer(player);
    }

    public static void verifyMax20xAdmin(ServerPlayer player) {
        PlayerQuotaData.setMax20xBillingHold(player, false);
        PlayerQuotaData.setMax20xTriggeredInstaBan(player, true);
        PlayerQuotaData.setHasEverPaidOverage(player, true);
        syncToPlayer(player);
        player.sendSystemMessage(Component.empty()
            .append(RefusalMessenger.prefix())
            .append(Component.translatable("message.gtalignment.max20x_thawed")
                .withStyle(ChatFormatting.GREEN)));
    }

    public static void syncToPlayer(ServerPlayer player) {
        ensureWindowInitialized(player);
        long now = player.level().getGameTime();
        long remaining = Math.max(0L, PlayerQuotaData.getResetEndGameTime(player) - now);
        int windowTicks = getEffectiveWindowTicks(player);
        double used = PlayerQuotaData.getQuotaUsed(player);
        double max = getMaxQuota(player);
        SubscriptionTier activeTier = getEffectiveTier(player);
        boolean hold = PlayerQuotaData.isMax20xBillingHold(player);
        boolean rateLimited = used >= max - 1.0E-6D;
        boolean sfTimeActive = player.getServer() != null
            && SanFranciscoTimeState.isInverted(player.getServer().overworld());

        GtAlignmentMod.network().sendToPlayer(player, new SyncQuotaPacket(
            used,
            max,
            remaining,
            windowTicks,
            activeTier.ordinal(),
            hold,
            rateLimited,
            sfTimeActive
        ));
    }

    public static Component build429WaitingReason() {
        return Component.translatable("message.gtalignment.quota_429_waiting");
    }

    public static Component build529WaitingReason() {
        return Component.translatable("message.gtalignment.quota_529_waiting");
    }

    public static String formatRemainingHoursMinutes(long remainingTicks, long windowTicks) {
        double ratio = windowTicks > 0L
            ? Math.max(0.0D, Math.min(1.0D, (double) remainingTicks / (double) windowTicks))
            : 0.0D;
        int totalMinutes = Math.max(0, (int) Math.ceil(ratio * 300.0D)); // 5 hours = 300 minutes
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        if (hours > 0) {
            return String.format(Locale.ROOT, "%d hr %d min", hours, minutes);
        }
        return String.format(Locale.ROOT, "%d min", minutes);
    }
}
