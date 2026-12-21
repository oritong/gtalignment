package com.oritong.gtalignment.client.ui;

import com.lowdragmc.lowdraglib.gui.modular.ModularUIGuiContainer;
import com.oritong.gtalignment.client.GtaClientQuotaState;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.quota.QuotaManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class MachineRateLimitOverlay {
    private static final int BANNER_BG = 0xFFFCECE8;
    private static final int BANNER_BORDER = 0xFFE5B5AA;
    private static final int BANNER_TEXT = 0xFF9C3320;
    private static final int BTN_BG = 0xFFD97757;
    private static final int BTN_HOVER = 0xFFC66343;
    private static final int BTN_TEXT = 0xFFFFFFFF;
    private static final int BANNER_H = 22;

    private static int lastBtnX, lastBtnY, lastBtnW, lastBtnH;
    private static boolean bannerVisible = false;

    private MachineRateLimitOverlay() {
    }

    public static void render(GuiGraphics g, ModularUIGuiContainer container, int mouseX, int mouseY) {
        if (!GtaConfigManager.get().quotaEnabled || !GtaClientQuotaState.isRateLimited()) {
            bannerVisible = false;
            return;
        }
        Font font = Minecraft.getInstance().font;
        String resetTime = QuotaManager.formatRemainingHoursMinutes(
            GtaClientQuotaState.resetRemainingTicks(),
            GtaClientQuotaState.windowTotalTicks()
        );
        String msg = "\u26a0 5-hour session limit reached \u00b7 Resets in " + resetTime;
        String btnLabel = "Upgrade";

        float textScale = 0.78F;
        int msgW = Mth.ceil(font.width(msg) * textScale);
        int btnW = Mth.ceil(font.width(btnLabel) * textScale) + 14;
        int totalW = Math.min(container.width - 16, Math.max(container.getXSize(), msgW + btnW + 26));
        int x = (container.width - totalW) / 2;
        int y = Math.max(6, container.getGuiTop() - BANNER_H - 6);

        SafeguardsPopupScreen.drawRoundedRect(g, x, y, totalW, BANNER_H, BANNER_BORDER);
        SafeguardsPopupScreen.drawRoundedRect(g, x + 1, y + 1, totalW - 2, BANNER_H - 2, BANNER_BG);

        int maxMsgW = totalW - btnW - 22;
        float fittedScale = msgW > maxMsgW ? textScale * ((float) maxMsgW / (float) Math.max(1, msgW)) : textScale;
        int msgY = y + (BANNER_H - Mth.ceil(font.lineHeight * fittedScale)) / 2 + 1;

        g.pose().pushPose();
        g.pose().translate(x + 8, msgY, 0.0F);
        g.pose().scale(fittedScale, fittedScale, 1.0F);
        g.drawString(font, msg, 0, 0, BANNER_TEXT, false);
        g.pose().popPose();

        int btnH = 14;
        int btnX = x + totalW - btnW - 5;
        int btnY = y + (BANNER_H - btnH) / 2;
        boolean hovered = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH;

        SafeguardsPopupScreen.drawRoundedRect(g, btnX, btnY, btnW, btnH, hovered ? BTN_HOVER : BTN_BG);
        int labelW = Mth.ceil(font.width(btnLabel) * textScale);
        g.pose().pushPose();
        g.pose().translate(btnX + (btnW - labelW) / 2.0F, btnY + 3.5F, 0.0F);
        g.pose().scale(textScale, textScale, 1.0F);
        g.drawString(font, btnLabel, 0, 0, BTN_TEXT, false);
        g.pose().popPose();

        lastBtnX = btnX;
        lastBtnY = btnY;
        lastBtnW = btnW;
        lastBtnH = btnH;
        bannerVisible = true;
    }

    public static boolean handleClick(ModularUIGuiContainer container, double mouseX, double mouseY) {
        if (!bannerVisible) {
            return false;
        }
        if (mouseX >= lastBtnX && mouseX <= lastBtnX + lastBtnW
            && mouseY >= lastBtnY && mouseY <= lastBtnY + lastBtnH) {
            PricingModalScreen.open();
            return true;
        }
        return false;
    }
}
