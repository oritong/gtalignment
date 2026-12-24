package com.oritong.gtalignment.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class GtaConfig {
    // Module 1: Opening popup & Risk control
    public boolean enabled = true;
    public boolean enableOpeningPopup = true;
    public boolean alwaysShowOpeningPopup = false;
    public boolean pretendSanFrancisco = false;
    public boolean monitorAllLanguages = true;
    public boolean testMode = false;

    public long newWorldTickWindow = 100L;

    public int chineseInputRiskWeight = 25;
    public int timezoneGuiRiskWeight = 5;
    public double timezoneGuiRiskChance = 0.25D;
    public int machineClusterRiskWeight = 3;
    public int machineClusterThreshold = 16;
    public int clusterScanIntervalTicks = 400;

    public int immunityDurationTicks = 6000;

    // Module 2: Constitutional Guardrail (recipe refusal) & Grandma cover
    public boolean refusalEnabled = true;
    public double refusalChance = 0.30D;
    public int refusalCooldownTicks = 160;
    public int refusalChatThrottleTicks = 400;
    public double refusalNotifyRadius = 16.0D;
    public double grandmaEasterEggChance = 0.02D;

    public List<String> refusalFalsePositiveKeywords = defaultFalsePositiveKeywords();
    public List<String> refusalHighRiskKeywords = defaultHighRiskKeywords();
    public List<String> refusalWhitelist = new ArrayList<>();

    // Module 3: 5-Hour Rolling Quota & Four-Tier Subscription Ladder
    public boolean quotaEnabled = true;
    public boolean quotaStrictPause = false;
    public double quotaBaseMax = 500.0D;
    public int quotaWindowRealTicks = 12000;
    public double quotaDrainHaiku = 0.05D;
    public double quotaDrainSonnet = 0.25D;
    public double quotaDrainOpus = 1.20D;
    public double quotaOpusWarningRatio = 0.85D;
    public double quotaOverloadChance = 0.01D;
    public int quotaOverloadDurationTicks = 60;
    public int quota429RetryRiskWeight = 5;
    public String quotaHudMode = "AUTO";
    public String quotaHudAnchor = "BOTTOM_LEFT";
    public float quotaHudAlpha = 0.78F;
    public int quotaHudOffsetX = 0;
    public int quotaHudOffsetY = 0;

    public boolean max20xAntiFraudEnabled = true;
    public int max20xMinPlayTimeTicks = 36000;
    public boolean max20xRequireAnyAnomaly = true;

    // Module 4: Extended Thinking Cover & Hallucination Ash
    public boolean thinkingEnabled = true;
    public double thinkingEuMultiplier = 1.5D;
    public double thinkingQuotaMultiplier = 1.25D;
    public double thinkingDoubleChance = 0.35D;
    public boolean thinkingOverflowReplacesOutput = true;
    public double thinkingOverflowNoIce = 0.40D;
    public double thinkingOverflowIce = 0.20D;
    public double thinkingOverflowPackedIce = 0.08D;
    public double thinkingOverflowBlueIce = 0.0D;

    // Module 5: 16A+ High-Amperage National Security Approval
    public boolean ampSecurityEnabled = true;
    public int ampSecurityThreshold = 16;
    public boolean ampStrictBlock = false;
    public double ampHearingRejectChance = 0.15D;
    public double ampHearingHighRiskRejectChance = 0.40D;

    // Module 6: Silent Quantization Routing & Fingerprint Probe
    public boolean degradeEnabled = true;
    public double degradeChance = 0.10D;
    public double degradeProbeQuotaRatio = 0.01D;
    public double degradeRerouteQuotaRatio = 0.01D;
    public double degradeRerouteSuccessChance = 0.80D;
    public double degradeCancelRiskChance = 0.25D;
    public int degradeCancelRiskAmount = 3;

    // Status overlay integration (AUTO: use Jade/TOP if installed, else crosshair pill)
    public String hatchStatusDisplayMode = "AUTO";

    public static List<String> defaultFalsePositiveKeywords() {
        return new ArrayList<>(List.of(
            "coal_coke",
            "coke_oven",
            "methane",
            "methanol",
            "cracking",
            "cracked",
            "ammonia",
            "coal_tar",
            "diesel"
        ));
    }

    public static List<String> defaultHighRiskKeywords() {
        return new ArrayList<>(List.of(
            "tnt",
            "itnt",
            "gunpowder",
            "dynamite",
            "nitroglycerin",
            "glyceryl",
            "gelled_toluene",
            "hydrofluoric_acid",
            "chlorine",
            "mercury",
            "cyanide",
            "benzene",
            "sulfuric_acid",
            "uranium",
            "plutonium",
            "radon",
            "naquadah"
        ));
    }

    public void sanitize() {
        newWorldTickWindow = Math.max(0L, newWorldTickWindow);
        chineseInputRiskWeight = clamp(chineseInputRiskWeight, 0, 100);
        timezoneGuiRiskWeight = clamp(timezoneGuiRiskWeight, 0, 100);
        timezoneGuiRiskChance = clamp01(timezoneGuiRiskChance);
        machineClusterRiskWeight = clamp(machineClusterRiskWeight, 0, 100);
        machineClusterThreshold = Math.max(0, machineClusterThreshold);
        clusterScanIntervalTicks = Math.max(20, clusterScanIntervalTicks);
        immunityDurationTicks = Math.max(0, immunityDurationTicks);

        refusalChance = clamp01(refusalChance);
        refusalCooldownTicks = Math.max(20, refusalCooldownTicks);
        refusalChatThrottleTicks = Math.max(0, refusalChatThrottleTicks);
        refusalNotifyRadius = Math.max(1.0D, refusalNotifyRadius);
        grandmaEasterEggChance = clamp01(grandmaEasterEggChance);

        if (refusalFalsePositiveKeywords == null) {
            refusalFalsePositiveKeywords = defaultFalsePositiveKeywords();
        }
        if (refusalHighRiskKeywords == null) {
            refusalHighRiskKeywords = defaultHighRiskKeywords();
        }
        if (refusalWhitelist == null) {
            refusalWhitelist = new ArrayList<>();
        }

        quotaBaseMax = Math.max(1.0D, quotaBaseMax);
        quotaWindowRealTicks = Math.max(200, quotaWindowRealTicks);
        quotaDrainHaiku = Math.max(0.0D, quotaDrainHaiku);
        quotaDrainSonnet = Math.max(0.0D, quotaDrainSonnet);
        quotaDrainOpus = Math.max(0.0D, quotaDrainOpus);
        quotaOpusWarningRatio = clamp01(quotaOpusWarningRatio);
        quotaOverloadChance = clamp01(quotaOverloadChance);
        quotaOverloadDurationTicks = Math.max(20, quotaOverloadDurationTicks);
        quota429RetryRiskWeight = clamp(quota429RetryRiskWeight, 0, 100);

        if (quotaHudMode == null) {
            quotaHudMode = "AUTO";
        } else {
            String normalized = quotaHudMode.trim().toUpperCase(Locale.ROOT);
            quotaHudMode = switch (normalized) {
                case "ALWAYS", "HIDDEN" -> normalized;
                default -> "AUTO";
            };
        }

        if (quotaHudAnchor == null) {
            quotaHudAnchor = "BOTTOM_LEFT";
        } else {
            String normalizedAnchor = quotaHudAnchor.trim().toUpperCase(Locale.ROOT);
            quotaHudAnchor = switch (normalizedAnchor) {
                case "BOTTOM_LEFT", "BOTTOM_RIGHT", "TOP_RIGHT", "MIDDLE_RIGHT", "TOP_LEFT" -> normalizedAnchor;
                default -> "BOTTOM_LEFT";
            };
        }

        quotaHudAlpha = Math.max(0.25F, Math.min(1.0F, quotaHudAlpha));

        max20xMinPlayTimeTicks = Math.max(0, max20xMinPlayTimeTicks);

        thinkingEuMultiplier = Math.max(1.0D, thinkingEuMultiplier);
        thinkingQuotaMultiplier = Math.max(0.0D, thinkingQuotaMultiplier);
        thinkingDoubleChance = clamp01(thinkingDoubleChance);
        thinkingOverflowNoIce = clamp01(thinkingOverflowNoIce);
        thinkingOverflowIce = clamp01(thinkingOverflowIce);
        thinkingOverflowPackedIce = clamp01(thinkingOverflowPackedIce);
        thinkingOverflowBlueIce = clamp01(thinkingOverflowBlueIce);

        ampSecurityThreshold = Math.max(1, ampSecurityThreshold);
        ampHearingRejectChance = clamp01(ampHearingRejectChance);
        ampHearingHighRiskRejectChance = clamp01(ampHearingHighRiskRejectChance);

        degradeChance = clamp01(degradeChance);
        degradeProbeQuotaRatio = clamp01(degradeProbeQuotaRatio);
        degradeRerouteQuotaRatio = clamp01(degradeRerouteQuotaRatio);
        degradeRerouteSuccessChance = clamp01(degradeRerouteSuccessChance);
        degradeCancelRiskChance = clamp01(degradeCancelRiskChance);
        degradeCancelRiskAmount = clamp(degradeCancelRiskAmount, 0, 100);

        if (hatchStatusDisplayMode == null) {
            hatchStatusDisplayMode = "AUTO";
        } else {
            String normalizedMode = hatchStatusDisplayMode.trim().toUpperCase(Locale.ROOT);
            hatchStatusDisplayMode = switch (normalizedMode) {
                case "AUTO", "CROSSHAIR", "HUD_MOD", "BOTH" -> normalizedMode;
                default -> "AUTO";
            };
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp01(double value) {
        return Math.max(0.0D, Math.min(1.0D, value));
    }
}
