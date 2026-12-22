package com.oritong.gtalignment.client;

import com.oritong.chocomocha_core.api.client.ClientHelper;
import com.oritong.chocomocha_core.api.client.TooltipBuilder;
import com.oritong.gtalignment.quota.SubscriptionTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class GtaClientTooltips {
    private GtaClientTooltips() {
    }

    public static void appendGrandmaCoverTooltip(List<Component> target) {
        boolean shiftDown = ClientHelper.isShiftDown();
        new TooltipBuilder()
            .line(Component.translatable("tooltip.gtalignment.grandma_cover.summary")
                .withStyle(ChatFormatting.GRAY))
            .when(shiftDown, builder -> builder
                .emptyLine()
                .line(Component.translatable("tooltip.gtalignment.grandma_cover.shift_detail")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC)))
            .when(!shiftDown, builder -> builder
                .line(Component.translatable("tooltip.gtalignment.hold_shift_hint")
                    .withStyle(ChatFormatting.DARK_GRAY)))
            .appendTo(target);
    }

    public static void appendOverageBillTooltip(List<Component> target) {
        boolean shiftDown = ClientHelper.isShiftDown();
        new TooltipBuilder()
            .line(Component.translatable("tooltip.gtalignment.api_overage_bill.summary")
                .withStyle(ChatFormatting.GRAY))
            .when(shiftDown, builder -> builder
                .emptyLine()
                .line(Component.translatable("tooltip.gtalignment.api_overage_bill.shift_detail")
                    .withStyle(ChatFormatting.AQUA)))
            .when(!shiftDown, builder -> builder
                .line(Component.translatable("tooltip.gtalignment.hold_shift_hint")
                    .withStyle(ChatFormatting.DARK_GRAY)))
            .appendTo(target);
    }

    public static void appendChipTooltip(List<Component> target, SubscriptionTier tier) {
        boolean shiftDown = ClientHelper.isShiftDown();
        String keyBase = switch (tier) {
            case PRO -> "tooltip.gtalignment.pro_chip";
            case MAX_5X -> "tooltip.gtalignment.max_5x_chip";
            default -> "tooltip.gtalignment.max_20x_chip";
        };
        ChatFormatting summaryColor = tier == SubscriptionTier.PRO ? ChatFormatting.AQUA : ChatFormatting.GOLD;

        new TooltipBuilder()
            .line(Component.translatable(keyBase + ".summary").withStyle(summaryColor))
            .when(shiftDown, builder -> builder
                .emptyLine()
                .line(Component.translatable(keyBase + ".shift_detail_1").withStyle(ChatFormatting.GRAY))
                .line(Component.translatable(keyBase + ".shift_detail_2")
                    .withStyle(tier.requiresAntiFraudCheck() ? ChatFormatting.RED : ChatFormatting.GREEN, ChatFormatting.ITALIC)))
            .when(!shiftDown, builder -> builder
                .line(Component.translatable("tooltip.gtalignment.hold_shift_hint")
                    .withStyle(ChatFormatting.DARK_GRAY)))
            .appendTo(target);
    }

    public static void appendExtendedThinkingTooltip(List<Component> target) {
        boolean shiftDown = ClientHelper.isShiftDown();
        new TooltipBuilder()
            .line(Component.translatable("tooltip.gtalignment.extended_thinking_cover.summary")
                .withStyle(ChatFormatting.GRAY))
            .when(shiftDown, builder -> builder
                .emptyLine()
                .line(Component.translatable("tooltip.gtalignment.extended_thinking_cover.shift_detail")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC)))
            .when(!shiftDown, builder -> builder
                .line(Component.translatable("tooltip.gtalignment.hold_shift_hint")
                    .withStyle(ChatFormatting.DARK_GRAY)))
            .appendTo(target);
    }

    public static void appendHallucinationAshTooltip(List<Component> target, int id) {
        new TooltipBuilder()
            .line(Component.translatable("tooltip.gtalignment.hallucination." + id)
                .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC))
            .line(Component.translatable("tooltip.gtalignment.hallucination_ash.confidence")
                .withStyle(ChatFormatting.DARK_GRAY))
            .appendTo(target);
    }

    public static void appendSenateStampTooltip(List<Component> target) {
        boolean shiftDown = ClientHelper.isShiftDown();
        new TooltipBuilder()
            .line(Component.translatable("tooltip.gtalignment.senate_approval_stamp.summary")
                .withStyle(ChatFormatting.GRAY))
            .when(shiftDown, builder -> builder
                .emptyLine()
                .line(Component.translatable("tooltip.gtalignment.senate_approval_stamp.shift_detail")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC)))
            .when(!shiftDown, builder -> builder
                .line(Component.translatable("tooltip.gtalignment.hold_shift_hint")
                    .withStyle(ChatFormatting.DARK_GRAY)))
            .appendTo(target);
    }

    public static void appendFingerprintProbeTooltip(List<Component> target, int mode) {
        boolean shiftDown = ClientHelper.isShiftDown();
        String modeKey = mode == 1
            ? "tooltip.gtalignment.fingerprint_probe.mode_reroute"
            : "tooltip.gtalignment.fingerprint_probe.mode_detect";
        new TooltipBuilder()
            .line(Component.translatable(modeKey)
                .withStyle(mode == 1 ? ChatFormatting.GOLD : ChatFormatting.AQUA))
            .line(Component.translatable("tooltip.gtalignment.fingerprint_probe.summary")
                .withStyle(ChatFormatting.GRAY))
            .when(shiftDown, builder -> builder
                .emptyLine()
                .line(Component.translatable("tooltip.gtalignment.fingerprint_probe.shift_detail")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC)))
            .when(!shiftDown, builder -> builder
                .line(Component.translatable("tooltip.gtalignment.hold_shift_hint")
                    .withStyle(ChatFormatting.DARK_GRAY)))
            .appendTo(target);
    }
}
