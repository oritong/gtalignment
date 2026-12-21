package com.oritong.gtalignment.client.ui;

import com.oritong.chocomocha_core.api.client.ClientHelper;
import com.oritong.gtalignment.client.GtaClientQuotaState;
import com.oritong.gtalignment.quota.SubscriptionTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.List;

public final class PricingModalScreen extends Screen {
    private static final int BACKDROP_COLOR = 0xB8141413;
    private static final int PANEL_BG = 0xFFFAF9F5;
    private static final int HEADER_BG = 0xFFF2F0E8;
    private static final int HEADER_DIVIDER = 0xFFE4E2D9;
    private static final int BORDER = 0xFFDCD9CE;
    private static final int CARD_BG = 0xFFFFFFFF;
    private static final int CARD_BORDER = 0xFFE2DFD4;
    private static final int ACCENT = 0xFFD97757;
    private static final int ACCENT_HOVER = 0xFFC66343;
    private static final int DISABLED_BG = 0xFFECE9DE;
    private static final int DISABLED_TEXT = 0xFF8C8A82;
    private static final int TITLE_COLOR = 0xFF191918;
    private static final int BODY_COLOR = 0xFF3D3D3A;
    private static final int MUTED_COLOR = 0xFF8C8A82;
    private static final int ERROR_BG = 0xFFFCECE8;
    private static final int ERROR_BORDER = 0xFFB4432C;
    private static final int ERROR_TEXT = 0xFF8F2917;

    private static final SubscriptionTier[] CARD_TIERS = {
        SubscriptionTier.PRO,
        SubscriptionTier.MAX_5X,
        SubscriptionTier.MAX_20X
    };

    private static final String[] CARD_DESCRIPTIONS = {
        "2,500 quota (5x Free), 1.25x reset speed, -50% cover drain.",
        "12,500 quota (5x Pro), 2.0x reset speed, -80% cover drain.",
        "50,000 quota (20x Pro), 3.0x reset speed, 100% exempt cover."
    };

    private static final String[] CARD_UPGRADE_LABELS = {
        "Upgrade to Pro",
        "Upgrade to Max 5x",
        "Upgrade to Max 20x"
    };

    private static final String[] CARD_DECLINED_KEYS = {
        "gui.gtalignment.pricing.declined.pro",
        "gui.gtalignment.pricing.declined.max_5x",
        "gui.gtalignment.pricing.declined.max_20x"
    };

    private final long openedAtNanos;
    private int declinedTierIndex = -1;
    private long errorShownAtNanos = 0L;

    // Layout hit-boxes
    private int panelX, panelY, panelW, panelH;
    private int closeBtnX, closeBtnY, closeBtnSize = 14;
    private final int[][] planBtnBounds = new int[3][4];
    private final boolean[] planBtnEnabled = new boolean[3];

    private PricingModalScreen() {
        super(Component.literal("GT:Alignment Plans"));
        this.openedAtNanos = System.nanoTime();
    }

    public static void open() {
        ClientHelper.execute(() -> Minecraft.getInstance().setScreen(new PricingModalScreen()));
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (mouseX >= closeBtnX && mouseX <= closeBtnX + closeBtnSize
                && mouseY >= closeBtnY && mouseY <= closeBtnY + closeBtnSize) {
                onClose();
                return true;
            }
            for (int i = 0; i < 3; i++) {
                if (!planBtnEnabled[i]) {
                    continue;
                }
                int[] b = planBtnBounds[i];
                if (mouseX >= b[0] && mouseX <= b[0] + b[2] && mouseY >= b[1] && mouseY <= b[1] + b[3]) {
                    declinedTierIndex = i;
                    errorShownAtNanos = System.nanoTime();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float t = Mth.clamp((System.nanoTime() - openedAtNanos) / 120_000_000.0F, 0.0F, 1.0F);
        float alpha = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
        float rise = (1.0F - alpha) * 4.0F;

        g.fill(0, 0, this.width, this.height, SafeguardsPopupScreen.applyAlpha(BACKDROP_COLOR, alpha));

        Font font = Minecraft.getInstance().font;
        SubscriptionTier currentTier = GtaClientQuotaState.activeTier();

        panelW = Mth.clamp((int) (this.width * 0.78F), 320, 460);
        int errorReserve = declinedTierIndex >= 0 ? 46 : 0;
        panelH = Math.min(this.height - 20, 178 + errorReserve);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        g.pose().pushPose();
        g.pose().translate(0.0F, rise, 0.0F);

        // Ambient shadow + rounded warm paper frame
        SafeguardsPopupScreen.drawRoundedRect(g, panelX - 2, panelY, panelW + 4, panelH + 4,
            SafeguardsPopupScreen.applyAlpha(0x1C000000, alpha));
        SafeguardsPopupScreen.drawRoundedRect(g, panelX - 1, panelY + 1, panelW + 2, panelH + 2,
            SafeguardsPopupScreen.applyAlpha(0x28000000, alpha));
        SafeguardsPopupScreen.drawRoundedRect(g, panelX, panelY, panelW, panelH,
            SafeguardsPopupScreen.applyAlpha(BORDER, alpha));
        SafeguardsPopupScreen.drawRoundedRect(g, panelX + 1, panelY + 1, panelW - 2, panelH - 2,
            SafeguardsPopupScreen.applyAlpha(PANEL_BG, alpha));

        // Header bar
        int headerH = 26;
        SafeguardsPopupScreen.drawTopRoundedRect(g, panelX + 1, panelY + 1, panelW - 2, headerH - 1,
            SafeguardsPopupScreen.applyAlpha(HEADER_BG, alpha));
        g.fill(panelX + 1, panelY + headerH, panelX + panelW - 1, panelY + headerH + 1,
            SafeguardsPopupScreen.applyAlpha(HEADER_DIVIDER, alpha));

        SafeguardsPopupScreen.drawBrandMark(g, panelX + 12, panelY + 8, SafeguardsPopupScreen.applyAlpha(ACCENT, alpha));
        g.drawString(font, Component.literal("GT:ALIGNMENT").withStyle(Style.EMPTY.withBold(true)),
            panelX + 26, panelY + 9, SafeguardsPopupScreen.applyAlpha(TITLE_COLOR, alpha), false);

        // Right-aligned close × button
        closeBtnX = panelX + panelW - 22;
        closeBtnY = panelY + 6;
        boolean closeHover = mouseX >= closeBtnX && mouseX <= closeBtnX + closeBtnSize
            && mouseY >= closeBtnY && mouseY <= closeBtnY + closeBtnSize;
        if (closeHover) {
            SafeguardsPopupScreen.drawRoundedRect(g, closeBtnX, closeBtnY, closeBtnSize, closeBtnSize,
                SafeguardsPopupScreen.applyAlpha(0xFFE2DFD4, alpha));
        }
        g.drawString(font, "\u00d7", closeBtnX + 4, closeBtnY + 3,
            SafeguardsPopupScreen.applyAlpha(BODY_COLOR, alpha), false);

        // Title line
        int titleY = panelY + headerH + 10;
        String heading = "Upgrade your GregTech compute plan";
        int hw = font.width(heading);
        g.drawString(font, Component.literal(heading).withStyle(Style.EMPTY.withBold(true)),
            panelX + (panelW - hw) / 2, titleY, SafeguardsPopupScreen.applyAlpha(TITLE_COLOR, alpha), false);

        // 3 plan cards (Pro / Max 5x / Max 20x)
        int padX = 14;
        int gap = 8;
        int cardW = (panelW - padX * 2 - gap * 2) / 3;
        int cardY = titleY + 18;
        int cardH = 108;

        for (int i = 0; i < 3; i++) {
            SubscriptionTier cardTier = CARD_TIERS[i];
            boolean recommended = cardTier == SubscriptionTier.MAX_20X;
            boolean isCurrent = currentTier == cardTier;
            boolean isIncluded = currentTier.rank() > cardTier.rank();
            boolean enabled = !isCurrent && !isIncluded;
            planBtnEnabled[i] = enabled;

            int cx = panelX + padX + i * (cardW + gap);
            int borderCol = recommended ? ACCENT : (isCurrent ? TITLE_COLOR : CARD_BORDER);

            SafeguardsPopupScreen.drawRoundedRect(g, cx, cardY, cardW, cardH,
                SafeguardsPopupScreen.applyAlpha(borderCol, alpha));
            SafeguardsPopupScreen.drawRoundedRect(g, cx + 1, cardY + 1, cardW - 2, cardH - 2,
                SafeguardsPopupScreen.applyAlpha(recommended ? 0xFFFFFBF8 : CARD_BG, alpha));

            if (recommended && enabled) {
                int pillW = 54;
                int pillX = cx + cardW - pillW - 6;
                SafeguardsPopupScreen.drawRoundedRect(g, pillX, cardY + 6, pillW, 10,
                    SafeguardsPopupScreen.applyAlpha(ACCENT, alpha));
                g.pose().pushPose();
                g.pose().translate(pillX + 5, cardY + 8, 0.0F);
                g.pose().scale(0.62F, 0.62F, 1.0F);
                g.drawString(font, "POPULAR", 0, 0, SafeguardsPopupScreen.applyAlpha(0xFFFFFFFF, alpha), false);
                g.pose().popPose();
            } else if (isCurrent) {
                int pillW = 46;
                int pillX = cx + cardW - pillW - 6;
                SafeguardsPopupScreen.drawRoundedRect(g, pillX, cardY + 6, pillW, 10,
                    SafeguardsPopupScreen.applyAlpha(TITLE_COLOR, alpha));
                g.pose().pushPose();
                g.pose().translate(pillX + 5, cardY + 8, 0.0F);
                g.pose().scale(0.62F, 0.62F, 1.0F);
                g.drawString(font, "ACTIVE", 0, 0, SafeguardsPopupScreen.applyAlpha(0xFFFFFFFF, alpha), false);
                g.pose().popPose();
            }

            // Plan name
            g.drawString(font, Component.literal(cardTier.displayName()).withStyle(Style.EMPTY.withBold(true)),
                cx + 8, cardY + 8, SafeguardsPopupScreen.applyAlpha(TITLE_COLOR, alpha), false);

            // Price
            g.pose().pushPose();
            g.pose().translate(cx + 8, cardY + 23, 0.0F);
            g.pose().scale(1.10F, 1.10F, 1.0F);
            g.drawString(font, cardTier.priceLabel(), 0, 0,
                SafeguardsPopupScreen.applyAlpha(recommended ? ACCENT : TITLE_COLOR, alpha), false);
            g.pose().popPose();

            // Description (wrapped, normal weight, zero shadow)
            float descScale = 0.72F;
            int descMaxW = Mth.floor((cardW - 16) / descScale);
            List<FormattedCharSequence> descLines = font.split(Component.literal(CARD_DESCRIPTIONS[i]), Math.max(10, descMaxW));
            g.pose().pushPose();
            g.pose().translate(cx + 8, cardY + 41, 0.0F);
            g.pose().scale(descScale, descScale, 1.0F);
            for (int l = 0; l < descLines.size(); l++) {
                g.drawString(font, descLines.get(l), 0, l * (font.lineHeight + 2),
                    SafeguardsPopupScreen.applyAlpha(BODY_COLOR, alpha), false);
            }
            g.pose().popPose();

            // Button at bottom of card
            int bx = cx + 8;
            int bw = cardW - 16;
            int bh = 20;
            int by = cardY + cardH - bh - 8;
            planBtnBounds[i][0] = bx;
            planBtnBounds[i][1] = by;
            planBtnBounds[i][2] = bw;
            planBtnBounds[i][3] = bh;

            String label = isCurrent ? "Current Plan" : (isIncluded ? "Included" : CARD_UPGRADE_LABELS[i]);
            boolean btnHover = enabled && mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh;
            int btnFill;
            int btnFg;
            if (!enabled) {
                btnFill = DISABLED_BG;
                btnFg = DISABLED_TEXT;
            } else if (recommended) {
                btnFill = btnHover ? ACCENT_HOVER : ACCENT;
                btnFg = 0xFFFFFFFF;
            } else {
                btnFill = btnHover ? 0xFFE3DFD4 : 0xFFECE9DE;
                btnFg = TITLE_COLOR;
            }
            SafeguardsPopupScreen.drawRoundedRect(g, bx, by, bw, bh, SafeguardsPopupScreen.applyAlpha(btnFill, alpha));

            float btnScale = 0.74F;
            int blw = Mth.ceil(font.width(label) * btnScale);
            float fit = blw + 8 > bw ? btnScale * ((float) (bw - 8) / (float) Math.max(1, blw)) : btnScale;
            int drawW = Mth.ceil(font.width(label) * fit);
            g.pose().pushPose();
            g.pose().translate(bx + (bw - drawW) / 2.0F, by + (bh - Mth.ceil(font.lineHeight * fit)) / 2.0F + 0.5F, 0.0F);
            g.pose().scale(fit, fit, 1.0F);
            g.drawString(font, label, 0, 0, SafeguardsPopupScreen.applyAlpha(btnFg, alpha), false);
            g.pose().popPose();
        }

        // Slide-out Stripe declined error box (tailored to target tier!)
        if (declinedTierIndex >= 0 && declinedTierIndex < CARD_DECLINED_KEYS.length) {
            float errT = Mth.clamp((System.nanoTime() - errorShownAtNanos) / 140_000_000.0F, 0.0F, 1.0F);
            float errEase = 1.0F - (1.0F - errT) * (1.0F - errT);
            int ex = panelX + padX;
            int ew = panelW - padX * 2;
            int eh = 36;
            int ey = cardY + cardH + 8 + Math.round((1.0F - errEase) * 6.0F);

            SafeguardsPopupScreen.drawRoundedRect(g, ex, ey, ew, eh,
                SafeguardsPopupScreen.applyAlpha(ERROR_BORDER, alpha * errEase));
            SafeguardsPopupScreen.drawRoundedRect(g, ex + 1, ey + 1, ew - 2, eh - 2,
                SafeguardsPopupScreen.applyAlpha(ERROR_BG, alpha * errEase));

            String errMsg = Component.translatable(CARD_DECLINED_KEYS[declinedTierIndex]).getString();
            float eScale = 0.72F;
            int eMaxW = Mth.floor((ew - 16) / eScale);
            List<FormattedCharSequence> eLines = font.split(Component.literal(errMsg), Math.max(10, eMaxW));
            g.pose().pushPose();
            g.pose().translate(ex + 8, ey + Math.max(4, (eh - Mth.ceil(eLines.size() * (font.lineHeight + 2) * eScale)) / 2), 0.0F);
            g.pose().scale(eScale, eScale, 1.0F);
            for (int l = 0; l < eLines.size(); l++) {
                g.drawString(font, eLines.get(l), 0, l * (font.lineHeight + 2),
                    SafeguardsPopupScreen.applyAlpha(ERROR_TEXT, alpha * errEase), false);
            }
            g.pose().popPose();
        }

        // Subtle footer hint
        g.pose().pushPose();
        g.pose().translate(panelX + padX, panelY + panelH - 11, 0.0F);
        g.pose().scale(0.68F, 0.68F, 1.0F);
        g.drawString(font, "*Current plan: " + currentTier.displayName() + " \u00b7 Press ESC to close.", 0, 0,
            SafeguardsPopupScreen.applyAlpha(MUTED_COLOR, alpha), false);
        g.pose().popPose();

        g.pose().popPose();
    }
}
