package com.oritong.gtalignment.client.ui;

import com.oritong.chocomocha_core.api.client.ClientHelper;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.client.GtaClientState;
import com.oritong.gtalignment.network.ConfirmOathPacket;
import com.oritong.gtalignment.quota.SubscriptionTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class InstaBanSuspensionScreen extends SafeguardsPopupScreen {
    private static final String STATUS_BADGE = "Status: Instant Suspension \u00b7 Payment & Velocity Anomaly";
    private static final String SIGNATURE_LINE_1 = "Regards,";
    private static final String SIGNATURE_LINE_2 = "GregTech's Trust, Safety & Billing Team";

    private static final String OATH_LEAD_KEY = "gui.gtalignment.instaban.oath_lead";
    private static final String OATH_BODY_KEY = "gui.gtalignment.instaban.oath_body";
    private static final String HOVER_CONFIRM_KEY = "gui.gtalignment.jumpscare.hover_hint";

    private static final int CARD_PAD_TOP = 12;
    private static final int CARD_PAD_BOTTOM = 12;
    private static final int CARD_PAD_LEFT = 14;
    private static final int CARD_PAD_RIGHT = 14;
    private static final int ACCENT_BAR_W = 3;
    private static final int OATH_LINE_STEP = 11;
    private static final float HOVER_HINT_SCALE = 0.78F;

    private final SubscriptionTier flaggedTier;
    private final List<String> paragraphs;

    private InstaBanSuspensionScreen(Player player, SubscriptionTier tier) {
        super(
            player,
            "Reference: TS-INSTABAN-" + tier.name().replace("_", "") + "-" + UUID.randomUUID()
        );
        this.flaggedTier = tier;
        String priceNoSpaces = tier.priceLabel().replace(" ", "");
        this.paragraphs = List.of(
            "Hello,",
            "Our automated anti-fraud systems detected a newly created Minecraft account attempting to activate a "
                + tier.displayName() + " (" + priceNoSpaces
                + ") plan shortly after joining the world, with zero prior Pro usage or legitimate tree-punching history. "
                + "This strongly matches patterns of unauthorized Creative-mode carding or bulk account farming.",
            "As a result, your access to GregTech has been immediately suspended and your "
                + tier.displayName() + " privileges have been placed on hold. This decision is final."
        );
    }

    public static void open(String tierName) {
        SubscriptionTier tier = SubscriptionTier.fromNameSafe(tierName);
        ClientHelper.execute(() -> {
            if (GtaClientState.isJumpscarePopupOpen()) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) {
                return;
            }
            GtaClientState.setJumpscarePopupOpen(true);
            mc.setScreen(new InstaBanSuspensionScreen(mc.player, tier));
        });
    }

    @Override
    protected int computeCardWidth(int screenW) {
        return Mth.clamp((int) (screenW * 0.58F), 320, 390);
    }

    @Override
    protected String statusBadgeText() {
        return STATUS_BADGE;
    }

    @Override
    protected int statusBadgeBgColor() {
        return STATUS_JUMPSCARE_BG;
    }

    @Override
    protected int statusBadgeTextColor() {
        return STATUS_JUMPSCARE_TEXT;
    }

    @Override
    protected List<String> bodyParagraphs() {
        return paragraphs;
    }

    @Override
    protected String signatureLine1() {
        return SIGNATURE_LINE_1;
    }

    @Override
    protected String signatureLine2() {
        return SIGNATURE_LINE_2;
    }

    private String oathLead() {
        return Component.translatable(OATH_LEAD_KEY, flaggedTier.displayName()).getString();
    }

    private String oathBody() {
        String monthlyUsd = flaggedTier == SubscriptionTier.MAX_5X ? "100" : "200";
        return Component.translatable(OATH_BODY_KEY, monthlyUsd).getString();
    }

    @Override
    protected int measureActionButtonHeight(Font font, int contentW) {
        int innerW = Math.max(40, contentW - CARD_PAD_LEFT - CARD_PAD_RIGHT - ACCENT_BAR_W);
        int leadLines = Math.max(1, splitLines(font, oathLead(), innerW).size());
        int bodyLines = Math.max(1, splitLines(font, oathBody(), innerW).size());
        int hintH = Mth.ceil(font.lineHeight * HOVER_HINT_SCALE) + 4;
        return CARD_PAD_TOP + leadLines * OATH_LINE_STEP + 4 + bodyLines * OATH_LINE_STEP + hintH + CARD_PAD_BOTTOM;
    }

    @Override
    protected void drawActionButton(
        GuiGraphics guiGraphics,
        Font font,
        int x,
        int y,
        int width,
        int height,
        boolean hovered,
        boolean pressed,
        float hoverProgress,
        float alpha
    ) {
        int bgColor = pressed
            ? OATH_CARD_BG_PRESSED
            : lerpColor(OATH_CARD_BG, OATH_CARD_BG_HOVER, hoverProgress);
        int borderColor = pressed
            ? ACCENT_PRESSED_COLOR
            : lerpColor(OATH_CARD_BORDER, ACCENT_COLOR, hoverProgress);

        drawRoundedRect(guiGraphics, x, y, width, height, applyAlpha(borderColor, alpha));
        drawRoundedRect(guiGraphics, x + 1, y + 1, width - 2, height - 2, applyAlpha(bgColor, alpha));
        guiGraphics.fill(x + 1, y + 2, x + 1 + ACCENT_BAR_W, y + height - 2, applyAlpha(ACCENT_COLOR, alpha));

        int textX = x + ACCENT_BAR_W + CARD_PAD_LEFT;
        int innerW = Math.max(40, width - CARD_PAD_LEFT - CARD_PAD_RIGHT - ACCENT_BAR_W);
        int ty = y + CARD_PAD_TOP;

        String hoverHint = Component.translatable(HOVER_CONFIRM_KEY).getString();

        for (FormattedCharSequence line : splitLines(font, oathLead(), innerW)) {
            guiGraphics.drawString(font, line, textX, ty, applyAlpha(OATH_LEAD_COLOR, alpha), false);
            ty += OATH_LINE_STEP;
        }
        ty += 4;

        for (FormattedCharSequence line : splitLines(font, oathBody(), innerW)) {
            guiGraphics.drawString(font, line, textX, ty, applyAlpha(OATH_BODY_COLOR, alpha), false);
            ty += OATH_LINE_STEP;
        }

        if (hoverProgress > 0.01F) {
            float hintAlpha = alpha * hoverProgress;
            int hintW = Mth.ceil(font.width(hoverHint) * HOVER_HINT_SCALE);
            int hx = x + width - CARD_PAD_RIGHT - hintW;
            int hy = y + height - CARD_PAD_BOTTOM - Mth.ceil(font.lineHeight * HOVER_HINT_SCALE) + 2;

            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(hx, hy, 0.0F);
            guiGraphics.pose().scale(HOVER_HINT_SCALE, HOVER_HINT_SCALE, 1.0F);
            guiGraphics.drawString(font, hoverHint, 0, 0, applyAlpha(OATH_LEAD_COLOR, hintAlpha), false);
            guiGraphics.pose().popPose();
        }
    }

    @Override
    protected void onActionPressed() {
        GtaClientState.setJumpscarePopupOpen(false);
        GtAlignmentMod.network().sendToServer(new ConfirmOathPacket(true));
        closePopup();
    }

    @Override
    protected void onPopupClosed() {
        GtaClientState.setJumpscarePopupOpen(false);
    }
}
