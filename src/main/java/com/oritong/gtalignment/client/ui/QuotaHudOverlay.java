package com.oritong.gtalignment.client.ui;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.oritong.gtalignment.client.GtaClientQuotaState;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.quota.QuotaManager;
import com.oritong.gtalignment.time.SanFranciscoTimeState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class QuotaHudOverlay {
    private static final int CARD_W = 148;
    private static final int CARD_H = 48;
    private static final int MARGIN = 10;

    private static final int CARD_BG = 0xFFFAF9F5;
    private static final int CARD_BORDER = 0xFFDCD9CE;
    private static final int SHADOW_OUTER = 0x1A000000;
    private static final int ACCENT = 0xFFD97757;
    private static final int ALERT_RED = 0xFFC83E2B;
    private static final int HOLD_BG = 0xFFB4432C;
    private static final int FREE_BADGE_BORDER = 0xFFB9B5A8;
    private static final int FREE_BADGE_TEXT = 0xFF5A5850;
    private static final int PRO_BADGE_BG = 0xFF3D3D3A;
    private static final int PRO_BADGE_TEXT = 0xFFFFFFFF;
    private static final int MAX5X_BADGE_BG = 0xFFF7E2D8;
    private static final int MAX5X_BADGE_TEXT = 0xFFB84A2E;
    private static final int BRAND_TEXT = 0xFF1F1F1D;
    private static final int LABEL_TEXT = 0xFF3D3D3A;
    private static final int MUTED_TEXT = 0xFF8C8A82;
    private static final int TRACK_BG = 0xFFE7E4DA;

    private static float fadeAlpha = 0.0F;
    private static long lastFrameNanos = System.nanoTime();

    public static final IGuiOverlay OVERLAY = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) {
            return;
        }
        renderReceiptToast(guiGraphics, mc.font, screenWidth);

        // Hide Usage HUD while ChatScreen is open so chat input & history are never obstructed.
        if (mc.screen instanceof ChatScreen) {
            return;
        }

        GtaConfig config = GtaConfigManager.get();
        if (!config.enabled || !config.quotaEnabled || "HIDDEN".equals(config.quotaHudMode)) {
            fadeAlpha = 0.0F;
            return;
        }
        if (!GtaClientQuotaState.isSynced()) {
            return;
        }

        long now = System.nanoTime();
        float dt = Mth.clamp((now - lastFrameNanos) / 1_000_000_000.0F, 0.001F, 0.1F);
        lastFrameNanos = now;

        boolean shouldShow = "ALWAYS".equals(config.quotaHudMode)
            || GtaClientQuotaState.quotaUsed() > 0.01D
            || GtaClientQuotaState.isBillingHold()
            || isLookingAtGtMachine(mc);

        float target = shouldShow ? 1.0F : 0.0F;
        float speed = dt / 0.18F;
        fadeAlpha = fadeAlpha < target
            ? Math.min(target, fadeAlpha + speed)
            : Math.max(target, fadeAlpha - speed);

        if (fadeAlpha <= 0.02F) {
            return;
        }

        renderQuotaCard(guiGraphics, mc, mc.font, screenWidth, screenHeight, config, fadeAlpha);
    };

    private QuotaHudOverlay() {
    }

    private static boolean isLookingAtGtMachine(Minecraft mc) {
        if (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.BLOCK || mc.level == null) {
            return false;
        }
        if (mc.hitResult instanceof BlockHitResult bhr) {
            return MetaMachine.getMachine(mc.level, bhr.getBlockPos()) != null;
        }
        return false;
    }

    private static int computeStatusEffectOffsetY(Minecraft mc) {
        if (mc.player == null) {
            return 0;
        }
        boolean hasBeneficial = false;
        boolean hasHarmful = false;
        for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            if (!effect.showIcon()) {
                continue;
            }
            if (effect.getEffect().isBeneficial()) {
                hasBeneficial = true;
            } else {
                hasHarmful = true;
            }
        }
        if (hasHarmful) {
            return 54; // 2 rows of vanilla status effect icons
        }
        if (hasBeneficial) {
            return 28; // 1 row of vanilla status effect icons
        }
        return 0;
    }

    private static void renderQuotaCard(
        GuiGraphics g,
        Minecraft mc,
        Font font,
        int screenWidth,
        int screenHeight,
        GtaConfig config,
        float animAlpha
    ) {
        String anchor = config.quotaHudAnchor == null ? "BOTTOM_LEFT" : config.quotaHudAnchor;
        int x;
        int y;
        switch (anchor) {
            case "BOTTOM_RIGHT" -> {
                x = screenWidth - CARD_W - MARGIN;
                y = screenHeight - CARD_H - MARGIN;
            }
            case "TOP_RIGHT" -> {
                x = screenWidth - CARD_W - MARGIN;
                y = MARGIN + computeStatusEffectOffsetY(mc);
            }
            case "MIDDLE_RIGHT" -> {
                x = screenWidth - CARD_W - MARGIN;
                y = (screenHeight - CARD_H) / 2;
            }
            case "TOP_LEFT" -> {
                x = MARGIN;
                y = MARGIN;
            }
            default -> { // BOTTOM_LEFT
                x = MARGIN;
                y = screenHeight - CARD_H - MARGIN;
            }
        }
        x += config.quotaHudOffsetX;
        y += config.quotaHudOffsetY;

        // Frosted glass split alpha: card base/border/shadow/track follow quotaHudAlpha,
        // while text, brand mark, progress bar fill, and badge stay crisp (>= 0.92f).
        float baseAlpha = animAlpha * Mth.clamp(config.quotaHudAlpha, 0.25F, 1.0F);
        float fgAlpha = animAlpha * Math.max(0.92F, Mth.clamp(config.quotaHudAlpha, 0.25F, 1.0F));

        // Ambient shadow + 2px rounded card border + semi-transparent warm paper fill
        SafeguardsPopupScreen.drawRoundedRect(g, x - 1, y + 1, CARD_W + 2, CARD_H + 2,
            SafeguardsPopupScreen.applyAlpha(SHADOW_OUTER, baseAlpha));
        SafeguardsPopupScreen.drawRoundedRect(g, x, y, CARD_W, CARD_H,
            SafeguardsPopupScreen.applyAlpha(CARD_BORDER, baseAlpha));
        SafeguardsPopupScreen.drawRoundedRect(g, x + 1, y + 1, CARD_W - 2, CARD_H - 2,
            SafeguardsPopupScreen.applyAlpha(CARD_BG, baseAlpha));

        // Top row: terracotta starburst + GT:ALIGNMENT + tier pill badge
        SafeguardsPopupScreen.drawBrandMark(g, x + 7, y + 6, SafeguardsPopupScreen.applyAlpha(ACCENT, fgAlpha));

        g.pose().pushPose();
        g.pose().translate(x + 20, y + 8, 0.0F);
        g.pose().scale(0.76F, 0.76F, 1.0F);
        g.drawString(font, Component.literal("GT:ALIGNMENT").withStyle(Style.EMPTY.withBold(true)),
            0, 0, SafeguardsPopupScreen.applyAlpha(BRAND_TEXT, fgAlpha), false);
        g.pose().popPose();

        String badgeText;
        int badgeBg;
        int badgeFg;
        boolean outlinedOnly = false;
        if (GtaClientQuotaState.isBillingHold()) {
            badgeText = "Hold";
            badgeBg = HOLD_BG;
            badgeFg = 0xFFFFFFFF;
        } else {
            switch (GtaClientQuotaState.activeTier()) {
                case MAX_20X -> {
                    badgeText = "Max 20x";
                    badgeBg = ACCENT;
                    badgeFg = 0xFFFFFFFF;
                }
                case MAX_5X -> {
                    badgeText = "Max 5x";
                    badgeBg = MAX5X_BADGE_BG;
                    badgeFg = MAX5X_BADGE_TEXT;
                }
                case PRO -> {
                    badgeText = "Pro";
                    badgeBg = PRO_BADGE_BG;
                    badgeFg = PRO_BADGE_TEXT;
                }
                default -> {
                    badgeText = "Free";
                    badgeBg = FREE_BADGE_BORDER;
                    badgeFg = FREE_BADGE_TEXT;
                    outlinedOnly = true;
                }
            }
        }

        float badgeScale = 0.68F;
        int bw = Mth.ceil(font.width(badgeText) * badgeScale) + 8;
        int bh = 10;
        int bx = x + CARD_W - 7 - bw;
        int by = y + 6;
        if (outlinedOnly) {
            SafeguardsPopupScreen.drawRoundedRect(g, bx, by, bw, bh, SafeguardsPopupScreen.applyAlpha(badgeBg, fgAlpha));
            SafeguardsPopupScreen.drawRoundedRect(g, bx + 1, by + 1, bw - 2, bh - 2,
                SafeguardsPopupScreen.applyAlpha(CARD_BG, baseAlpha));
        } else {
            SafeguardsPopupScreen.drawRoundedRect(g, bx, by, bw, bh, SafeguardsPopupScreen.applyAlpha(badgeBg, fgAlpha));
        }

        g.pose().pushPose();
        g.pose().translate(bx + 4, by + 2, 0.0F);
        g.pose().scale(badgeScale, badgeScale, 1.0F);
        g.drawString(font, badgeText, 0, 0, SafeguardsPopupScreen.applyAlpha(badgeFg, fgAlpha), false);
        g.pose().popPose();

        // Middle row: "Current session (5h rolling)" + right-aligned percentage
        double ratio = GtaClientQuotaState.usageRatio();
        int pct = (int) Math.round(ratio * 100.0D);
        String pctText = pct + "%";

        float labelScale = 0.68F;
        g.pose().pushPose();
        g.pose().translate(x + 7, y + 20, 0.0F);
        g.pose().scale(labelScale, labelScale, 1.0F);
        g.drawString(font, "Current session (5h rolling)", 0, 0,
            SafeguardsPopupScreen.applyAlpha(LABEL_TEXT, fgAlpha), false);
        g.pose().popPose();

        int pctW = Mth.ceil(font.width(pctText) * labelScale);
        int pctColor = ratio >= 0.80D ? ALERT_RED : LABEL_TEXT;
        g.pose().pushPose();
        g.pose().translate(x + CARD_W - 7 - pctW, y + 20, 0.0F);
        g.pose().scale(labelScale, labelScale, 1.0F);
        g.drawString(font, pctText, 0, 0, SafeguardsPopupScreen.applyAlpha(pctColor, fgAlpha), false);
        g.pose().popPose();

        // Progress bar (track uses baseAlpha; active fill uses crisp fgAlpha)
        int barX = x + 7;
        int barY = y + 29;
        int barW = CARD_W - 14;
        int barH = 4;
        SafeguardsPopupScreen.drawRoundedRect(g, barX, barY, barW, barH,
            SafeguardsPopupScreen.applyAlpha(TRACK_BG, baseAlpha));
        int fillW = ratio <= 0.0D ? 0 : Math.max(4, Math.min(barW, (int) Math.round(barW * ratio)));
        if (fillW > 0) {
            int fillColor = ratio >= 0.80D ? ALERT_RED : ACCENT;
            SafeguardsPopupScreen.drawRoundedRect(g, barX, barY, fillW, barH,
                SafeguardsPopupScreen.applyAlpha(fillColor, fgAlpha));
        }

        // Bottom row: "Resets in X hr Y min" (+ " · PST" when SF time active or pretendSanFrancisco)
        String resetTime = QuotaManager.formatRemainingHoursMinutes(
            GtaClientQuotaState.resetRemainingTicks(),
            GtaClientQuotaState.windowTotalTicks()
        );
        boolean pstActive = GtaClientQuotaState.isSfTimeActive()
            || SanFranciscoTimeState.isClientInverted()
            || config.pretendSanFrancisco;
        String footer = "Resets in " + resetTime + (pstActive ? " \u00b7 PST" : "");

        g.pose().pushPose();
        g.pose().translate(x + 7, y + 37, 0.0F);
        g.pose().scale(0.66F, 0.66F, 1.0F);
        g.drawString(font, footer, 0, 0, SafeguardsPopupScreen.applyAlpha(MUTED_TEXT, fgAlpha), false);
        g.pose().popPose();
    }

    private static void renderReceiptToast(GuiGraphics g, Font font, int screenWidth) {
        String code = GtaClientQuotaState.activeReceiptCode();
        if (code == null) {
            return;
        }
        float elapsed = GtaClientQuotaState.receiptElapsedSeconds();
        float alpha = 1.0F;
        float slideY = 0.0F;
        if (elapsed < 0.16F) {
            float t = elapsed / 0.16F;
            alpha = t;
            slideY = (1.0F - t) * -10.0F;
        } else if (elapsed > 3.6F) {
            alpha = Mth.clamp((4.0F - elapsed) / 0.4F, 0.0F, 1.0F);
        }

        String text = Component.translatable("message.gtalignment.receipt_toast", code).getString();
        float scale = 0.80F;
        int tw = Mth.ceil(font.width(text) * scale);
        int w = Math.min(screenWidth - 20, tw + 24);
        int h = 22;
        int x = (screenWidth - w) / 2;
        int y = Math.round(10 + slideY);

        SafeguardsPopupScreen.drawRoundedRect(g, x - 1, y + 1, w + 2, h + 2,
            SafeguardsPopupScreen.applyAlpha(SHADOW_OUTER, alpha));
        SafeguardsPopupScreen.drawRoundedRect(g, x, y, w, h,
            SafeguardsPopupScreen.applyAlpha(CARD_BORDER, alpha));
        SafeguardsPopupScreen.drawRoundedRect(g, x + 1, y + 1, w - 2, h - 2,
            SafeguardsPopupScreen.applyAlpha(CARD_BG, alpha));
        // Left green paid indicator stripe
        g.fill(x + 1, y + 2, x + 4, y + h - 2, SafeguardsPopupScreen.applyAlpha(0xFF3E8E5A, alpha));

        g.pose().pushPose();
        g.pose().translate(x + 12, y + 7, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.drawString(font, text, 0, 0, SafeguardsPopupScreen.applyAlpha(BRAND_TEXT, alpha), false);
        g.pose().popPose();
    }
}
