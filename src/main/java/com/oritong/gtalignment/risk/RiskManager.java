package com.oritong.gtalignment.risk;

import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.effect.GtaEffects;
import com.oritong.gtalignment.network.ShowPopupPacket;
import com.oritong.gtalignment.quota.PlayerQuotaData;
import com.oritong.gtalignment.quota.QuotaManager;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public final class RiskManager {
    private static final Pattern CJK_PATTERN = Pattern.compile("[\\u4e00-\\u9fff]");
    private static final Map<UUID, PlayerEnvState> PLAYER_ENV = new ConcurrentHashMap<>();

    public record PlayerEnvState(String languageCode, boolean enUs, boolean utcPlus8) {
    }

    private RiskManager() {
    }

    public static boolean containsChinese(String text) {
        return text != null && !text.isEmpty() && CJK_PATTERN.matcher(text).find();
    }

    public static void updatePlayerEnvironment(ServerPlayer player, String languageCode, boolean utcPlus8) {
        String normalized = languageCode == null ? "" : languageCode.trim().toLowerCase();
        boolean isEnUs = "en_us".equals(normalized);
        PLAYER_ENV.put(player.getUUID(), new PlayerEnvState(normalized, isEnUs, utcPlus8));
    }

    public static void removePlayer(UUID playerId) {
        PLAYER_ENV.remove(playerId);
    }

    public static PlayerEnvState getEnvironment(ServerPlayer player) {
        return PLAYER_ENV.getOrDefault(player.getUUID(), new PlayerEnvState("", false, false));
    }

    public static boolean isMonitoringActive(ServerPlayer player) {
        GtaConfig config = GtaConfigManager.get();
        if (!config.enabled) {
            return false;
        }
        if (isImmune(player)) {
            return false;
        }
        return config.monitorAllLanguages || getEnvironment(player).enUs();
    }

    public static boolean isImmune(ServerPlayer player) {
        MobEffectInstance effect = player.getEffect(GtaEffects.clearedBySafeguards());
        if (effect != null && effect.getDuration() > 0) {
            return true;
        }
        // Keep persisted NBT synced if the status effect was cleared externally (e.g. /effect clear).
        if (PlayerRiskData.getNormalImmunityTicks(player) > 0) {
            PlayerRiskData.setNormalImmunityTicks(player, 0);
        }
        return false;
    }

    public static void tickImmunity(ServerPlayer player) {
        MobEffectInstance effect = player.getEffect(GtaEffects.clearedBySafeguards());
        int syncedTicks = effect != null ? Math.max(0, effect.getDuration()) : 0;
        if (PlayerRiskData.getNormalImmunityTicks(player) != syncedTicks) {
            PlayerRiskData.setNormalImmunityTicks(player, syncedTicks);
        }
    }

    public static int addRisk(ServerPlayer player, int delta) {
        if (!isMonitoringActive(player) || delta <= 0) {
            return PlayerRiskData.getRiskScore(player);
        }
        return applyRiskChange(player, PlayerRiskData.getRiskScore(player) + delta, true);
    }

    public static int setRiskAdmin(ServerPlayer player, int value) {
        return applyRiskChange(player, value, true);
    }

    public static int addRiskAdmin(ServerPlayer player, int delta) {
        return applyRiskChange(player, PlayerRiskData.getRiskScore(player) + delta, true);
    }

    private static int applyRiskChange(ServerPlayer player, int targetValue, boolean triggerPopupAtMax) {
        int clamped = PlayerRiskData.clamp(targetValue);
        PlayerRiskData.setRiskScore(player, clamped);
        if (triggerPopupAtMax && clamped >= PlayerRiskData.MAX_RISK) {
            GtAlignmentMod.network().sendToPlayer(player, new ShowPopupPacket(ShowPopupPacket.PopupType.JUMPSCARE));
        }
        return clamped;
    }

    public static void onChineseInputDetected(ServerPlayer player) {
        if (!isMonitoringActive(player)) {
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        player.sendSystemMessage(Component.translatable("message.gtalignment.risk_chinese_input"));
        addRisk(player, config.chineseInputRiskWeight);
    }

    public static void onMachineGuiOpened(ServerPlayer player) {
        if (!isMonitoringActive(player)) {
            return;
        }
        PlayerEnvState env = getEnvironment(player);
        if (!env.utcPlus8()) {
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        if (config.timezoneGuiRiskWeight <= 0 || config.timezoneGuiRiskChance <= 0.0D) {
            return;
        }
        if (player.getRandom().nextDouble() < config.timezoneGuiRiskChance) {
            player.sendSystemMessage(Component.translatable("message.gtalignment.risk_timezone_mismatch"));
            addRisk(player, config.timezoneGuiRiskWeight);
        }
    }

    public static void onClusterThresholdExceeded(ServerPlayer player) {
        if (!isMonitoringActive(player)) {
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        if (config.machineClusterRiskWeight <= 0) {
            return;
        }
        addRisk(player, config.machineClusterRiskWeight);
    }

    public static void resolveBillingAppeal(ServerPlayer player) {
        PlayerRiskData.setRiskScore(player, 0);
        // Anti-carding appeal intentionally does NOT grant the "Cleared by Safeguards" immunity buff.
        if (PlayerQuotaData.isMax20xBillingHold(player)) {
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.max20x_hold_reminder")
                    .withStyle(ChatFormatting.YELLOW)));
        }
        QuotaManager.syncToPlayer(player);
    }

    public static void grantSafeguardsClearance(ServerPlayer player) {
        GtaConfig config = GtaConfigManager.get();
        int immunityTicks = Math.max(0, config.immunityDurationTicks);
        PlayerRiskData.setRiskScore(player, 0);
        PlayerRiskData.setNormalImmunityTicks(player, immunityTicks);
        if (immunityTicks > 0) {
            player.addEffect(new MobEffectInstance(
                GtaEffects.clearedBySafeguards(),
                immunityTicks,
                0,
                false,
                true,
                true
            ));
        }
        if (PlayerQuotaData.isMax20xBillingHold(player)) {
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.max20x_hold_reminder")
                    .withStyle(ChatFormatting.YELLOW)));
        }
        QuotaManager.syncToPlayer(player);
    }
}
