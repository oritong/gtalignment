package com.oritong.gtalignment.client.ui;

import com.oritong.chocomocha_core.api.client.ClientHelper;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.client.GtaClientState;
import com.oritong.gtalignment.network.ConfirmOathPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public final class JumpscareSuspensionScreen extends SafeguardsPopupScreen {
    private static final List<String> PARAGRAPHS = List.of(
        "Hello,",
        "An internal investigation of suspicious signals associated with your account (Risk Score: 100%) indicates a violation of our Usage Policy. As a result, your access to GregTech has been suspended. This decision is final."
    );
    private static final String STATUS_BADGE = "PERMANENTLY SUSPENDED \u00b7 RISK SCORE 100%";
    private static final String SIGNATURE_LINE_1 = "Regards,";
    private static final String SIGNATURE_LINE_2 = "GregTech's Safeguards Team";

    private static final String OATH_LEAD_KEY = "gui.gtalignment.jumpscare.oath_lead";
    private static final String OATH_BODY_KEY = "gui.gtalignment.jumpscare.oath_body";
    private static final String HOVER_CONFIRM_KEY = "gui.gtalignment.jumpscare.hover_hint";

    private static final int CARD_PAD_TOP = 12;
    private static final int CARD_PAD_BOTTOM = 12;
    private static final int CARD_PAD_LEFT = 14;
    private static final int CARD_PAD_RIGHT = 14;
    private static final int ACCENT_BAR_W = 3;
    private static final int OATH_LINE_STEP = 11;
    private static final float HOVER_HINT_SCALE = 0.78F;

    private JumpscareSuspensionScreen(Player player) {
        super(player);
    }

    public static void open() {
        ClientHelper.execute(() -> {
            if (GtaClientState.isJumpscarePopupOpen()) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) {
                return;
            }
            GtaClientState.setJumpscarePopupOpen(true);
            mc.setScreen(new JumpscareSuspensionScreen(mc.player));
        });
    }

    @Override
    protected int computeCardWidth(int screenW) {
        return Mth.clamp((int) (screenW * 0.56F), 320, 380);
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
        return PARAGRAPHS;
    }

    @Override
    protected String signatureLine1() {
        return SIGNATURE_LINE_1;
    }

    @Override
    protected String signatureLine2() {
        return SIGNATURE_LINE_2;
    }

    @Override
    protected int measureActionButtonHeight(Font font, int contentW) {
        int innerW = Math.max(40, contentW - CARD_PAD_LEFT - CARD_PAD_RIGHT - ACCENT_BAR_W);
        String lead = Component.translatable(OATH_LEAD_KEY).getString();
        String body = Component.translatable(OATH_BODY_KEY).getString();
        int leadLines = Math.max(1, splitLines(font, lead, innerW).size());
        int bodyLines = Math.max(1, splitLines(font, body, innerW).size());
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

        // Rounded outer border + inner warm surface
        drawRoundedRect(guiGraphics, x, y, width, height, applyAlpha(borderColor, alpha));
        drawRoundedRect(guiGraphics, x + 1, y + 1, width - 2, height - 2, applyAlpha(bgColor, alpha));

        // 3px left terracotta accent bar (respecting rounded left edge)
        guiGraphics.fill(x + 1, y + 2, x + 1 + ACCENT_BAR_W, y + height - 2, applyAlpha(ACCENT_COLOR, alpha));

        int textX = x + ACCENT_BAR_W + CARD_PAD_LEFT;
        int innerW = Math.max(40, width - CARD_PAD_LEFT - CARD_PAD_RIGHT - ACCENT_BAR_W);
        int ty = y + CARD_PAD_TOP;

        String lead = Component.translatable(OATH_LEAD_KEY).getString();
        String body = Component.translatable(OATH_BODY_KEY).getString();
        String hoverHint = Component.translatable(HOVER_CONFIRM_KEY).getString();

        // First line lead sentence in deeper terracotta red (no shadow, non-bold)
        for (FormattedCharSequence line : splitLines(font, lead, innerW)) {
            guiGraphics.drawString(font, line, textX, ty, applyAlpha(OATH_LEAD_COLOR, alpha), false);
            ty += OATH_LINE_STEP;
        }
        ty += 4;

        // Full Kira Yoshikage Steve oath (normal weight, no shadow, relaxed 11px spacing)
        for (FormattedCharSequence line : splitLines(font, body, innerW)) {
            guiGraphics.drawString(font, line, textX, ty, applyAlpha(OATH_BODY_COLOR, alpha), false);
            ty += OATH_LINE_STEP;
        }

        // Bottom-right hover confirmation hint fading in smoothly on hover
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
        GtAlignmentMod.network().sendToServer(new ConfirmOathPacket());
        closePopup();
    }

    @Override
    protected void onPopupClosed() {
        GtaClientState.setJumpscarePopupOpen(false);
    }
}
