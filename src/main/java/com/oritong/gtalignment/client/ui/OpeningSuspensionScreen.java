package com.oritong.gtalignment.client.ui;

import com.oritong.chocomocha_core.api.client.ClientHelper;
import com.oritong.gtalignment.client.GtaClientState;
import com.oritong.gtalignment.config.GtaConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public final class OpeningSuspensionScreen extends SafeguardsPopupScreen {
    private static final List<String> PARAGRAPHS = List.of(
        "Hello,",
        "Our automated systems detected suspicious signals associated with your Minecraft client (zh_cn / UTC+8), which indicate a violation of our Supported Regions Policy and Acceptable Block Usage Policy. As a result, access to your world and GregTech operations has been suspended.",
        "Please note that this action was taken following an automatic review of your recent activities. Appeals submitted from unsupported timezones cannot be processed."
    );
    private static final String STATUS_BADGE = "Status: Suspended  \u00b7  Automated Review";
    private static final String SIGNATURE_LINE_1 = "Regards,";
    private static final String SIGNATURE_LINE_2 = "GregTech's Safeguards Team";
    private static final String BUTTON_KEY = "gui.gtalignment.opening.button";

    private OpeningSuspensionScreen(Player player) {
        super(player);
    }

    public static void open() {
        ClientHelper.execute(() -> {
            if (GtaClientState.isOpeningPopupOpen()) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) {
                return;
            }
            GtaClientState.setOpeningPopupOpen(true);
            mc.setScreen(new OpeningSuspensionScreen(mc.player));
        });
    }

    @Override
    protected int computeCardWidth(int screenW) {
        return Mth.clamp((int) (screenW * 0.50F), 280, 350);
    }

    @Override
    protected String statusBadgeText() {
        return STATUS_BADGE;
    }

    @Override
    protected int statusBadgeBgColor() {
        return STATUS_OPENING_BG;
    }

    @Override
    protected int statusBadgeTextColor() {
        return STATUS_OPENING_TEXT;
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
        return 24;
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
        int fill = pressed
            ? ACCENT_PRESSED_COLOR
            : lerpColor(ACCENT_COLOR, ACCENT_HOVER_COLOR, hoverProgress);
        drawRoundedRect(guiGraphics, x, y, width, height, applyAlpha(fill, alpha));

        String buttonText = Component.translatable(BUTTON_KEY).getString();
        int textW = font.width(buttonText);
        float textScale = textW + 12 > width ? Math.max(0.75F, (float) (width - 12) / (float) Math.max(1, textW)) : 1.0F;
        int drawW = Mth.ceil(textW * textScale);
        int drawH = Mth.ceil(font.lineHeight * textScale);
        int tx = x + (width - drawW) / 2;
        int ty = y + (height - drawH) / 2 + 1;

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(tx, ty, 0.0F);
        guiGraphics.pose().scale(textScale, textScale, 1.0F);
        guiGraphics.drawString(font, buttonText, 0, 0, applyAlpha(BUTTON_TEXT_COLOR, alpha), false);
        guiGraphics.pose().popPose();
    }

    @Override
    protected void onActionPressed() {
        GtaConfigManager.update(cfg -> cfg.pretendSanFrancisco = true);
        GtaClientState.setOpeningPopupOpen(false);
        GtaClientState.reportAfterOpeningOath();
        closePopup();
    }

    @Override
    protected void onPopupClosed() {
        GtaClientState.setOpeningPopupOpen(false);
    }
}
