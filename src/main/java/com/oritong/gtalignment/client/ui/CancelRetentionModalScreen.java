package com.oritong.gtalignment.client.ui;

import com.oritong.chocomocha_core.api.client.ClientHelper;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.network.ConfirmCancelModalPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * Dark-pattern retention modal for exposed quantized (INT2) hatches.
 */
public final class CancelRetentionModalScreen extends Screen {
    private static final int BACKDROP_COLOR = 0xB8141413;
    private static final int PANEL_BG = 0xFFFAF9F5;
    private static final int HEADER_BG = 0xFFF2F0E8;
    private static final int HEADER_DIVIDER = 0xFFE4E2D9;
    private static final int BORDER = 0xFFDCD9CE;
    private static final int DIVIDER = 0xFFE6E4DC;
    private static final int ACCENT = 0xFFD97757;
    private static final int ACCENT_HOVER = 0xFFC66343;
    private static final int BRAND_COLOR = 0xFF1F1F1D;
    private static final int TITLE_COLOR = 0xFF191918;
    private static final int BODY_COLOR = 0xFF3D3D3A;
    private static final int MUTED_COLOR = 0xFF8C8A82;
    private static final int RADIO_BG = 0xFFF4F2EB;
    private static final int RADIO_BG_HOVER = 0xFFECE9DF;
    private static final int RADIO_BORDER = 0xFFC9C5B8;
    private static final int CANCEL_BTN_BG = 0xFFF1EFE8;
    private static final int CANCEL_BTN_BG_HOVER = 0xFFE7E4DB;
    private static final int CANCEL_BTN_BORDER = 0xFFD1CEC2;
    private static final int CANCEL_BTN_TEXT = 0xFF6B6961;
    private static final int CANCEL_BTN_DISABLED_TEXT = 0xFFB5B2A8;

    private static final long ENTRANCE_NANOS = 120_000_000L;

    private final BlockPos hatchPos;
    private final int ratedAmps;
    private final boolean preview;
    private final long openedAtNanos;

    private int selectedReason = -1;
    private final int[][] reasonBounds = new int[4][4];
    private int cardX, cardY, cardW, cardH;
    private int closeBtnX, closeBtnY, closeBtnSize = 14;
    private int keepBtnX, keepBtnY, keepBtnW, keepBtnH = 26;
    private int cancelBtnX, cancelBtnY, cancelBtnW, cancelBtnH = 16;
    private float currentScale = 1.0F;

    private CancelRetentionModalScreen(BlockPos hatchPos, int ratedAmps, boolean preview) {
        super(Component.translatable("gui.gtalignment.cancel.title"));
        this.hatchPos = hatchPos;
        this.ratedAmps = Math.max(2, ratedAmps);
        this.preview = preview;
        this.openedAtNanos = System.nanoTime();
    }

    public static void open(BlockPos pos, int ratedAmps, boolean preview) {
        ClientHelper.execute(() -> Minecraft.getInstance().setScreen(new CancelRetentionModalScreen(pos, ratedAmps, preview)));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    private double toCardMouseX(double mouseX) {
        if (currentScale >= 1.0F) {
            return mouseX;
        }
        double cx = width / 2.0D;
        return cx + (mouseX - cx) / currentScale;
    }

    private double toCardMouseY(double mouseY) {
        if (currentScale >= 1.0F) {
            return mouseY;
        }
        double cy = height / 2.0D;
        return cy + (mouseY - cy) / currentScale;
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void playClick(float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSoundManager() != null) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), pitch, 0.75F));
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        double mx = toCardMouseX(mouseX);
        double my = toCardMouseY(mouseY);

        if (hit(mx, my, closeBtnX, closeBtnY, closeBtnSize, closeBtnSize)) {
            onClose();
            return true;
        }
        for (int i = 0; i < 4; i++) {
            int[] b = reasonBounds[i];
            if (hit(mx, my, b[0], b[1], b[2], b[3])) {
                selectedReason = i;
                playClick(1.12F);
                return true;
            }
        }
        // Dark-pattern giant primary button: always clickable without choosing a reason!
        if (hit(mx, my, keepBtnX, keepBtnY, keepBtnW, keepBtnH)) {
            playClick(0.95F);
            GtAlignmentMod.network().sendToServer(new ConfirmCancelModalPacket(hatchPos, false, preview));
            onClose();
            return true;
        }
        // Tiny low-contrast cancel button: requires selecting 1 reason first.
        if (selectedReason >= 0 && hit(mx, my, cancelBtnX, cancelBtnY, cancelBtnW, cancelBtnH)) {
            playClick(1.25F);
            GtAlignmentMod.network().sendToServer(new ConfirmCancelModalPacket(hatchPos, true, preview));
            onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        long elapsed = System.nanoTime() - openedAtNanos;
        float t = Math.min(1.0F, Math.max(0.0F, elapsed / (float) ENTRANCE_NANOS));
        float eased = 1.0F - (1.0F - t) * (1.0F - t);
        float alpha = eased;
        float riseY = (1.0F - eased) * 4.0F;

        g.fill(0, 0, width, height, SafeguardsPopupScreen.applyAlpha(BACKDROP_COLOR, alpha));

        cardW = Mth.clamp((int) (width * 0.54F), 295, 370);
        int padX = 20;
        int innerW = cardW - padX * 2;

        String subtitle = Component.translatable("gui.gtalignment.cancel.subtitle", ratedAmps).getString();
        float subScale = 0.84F;
        List<FormattedCharSequence> subLines = font.split(
            Component.literal(subtitle).withStyle(Style.EMPTY),
            Math.max(120, Mth.floor(innerW / subScale))
        );
        int subH = Mth.ceil(subLines.size() * 10.0F * subScale);

        String[] reasons = {
            Component.translatable("gui.gtalignment.cancel.reason.1").getString(),
            Component.translatable("gui.gtalignment.cancel.reason.2", ratedAmps).getString(),
            Component.translatable("gui.gtalignment.cancel.reason.3").getString(),
            Component.translatable("gui.gtalignment.cancel.reason.4").getString()
        };
        float reasonScale = 0.84F;
        int reasonMaxW = Math.max(120, Mth.floor((innerW - 22) / reasonScale));
        List<List<FormattedCharSequence>> wrappedReasons = new ArrayList<>(4);
        int reasonsTotalH = 0;
        for (int i = 0; i < 4; i++) {
            List<FormattedCharSequence> lines = font.split(Component.literal(reasons[i]).withStyle(Style.EMPTY), reasonMaxW);
            wrappedReasons.add(lines);
            int rowH = Math.max(10, Mth.ceil(lines.size() * 9.5F * reasonScale)) + 8;
            reasonsTotalH += rowH + 5;
        }

        cardH = 26 + 13 + 16 + 4 + subH + 10 + reasonsTotalH + 4 + 1 + 10 + keepBtnH + 9 + cancelBtnH + 11;
        cardX = (width - cardW) / 2;
        cardY = Math.max(8, (height - cardH) / 2);

        float scale = cardH > height - 12 ? Math.max(0.75F, (height - 12) / (float) cardH) : 1.0F;
        this.currentScale = scale;
        double mx = toCardMouseX(mouseX);
        double my = toCardMouseY(mouseY);

        g.pose().pushPose();
        if (scale < 1.0F) {
            float cx = width / 2.0F;
            float cy = height / 2.0F;
            g.pose().translate(cx, cy + riseY, 0.0F);
            g.pose().scale(scale, scale, 1.0F);
            g.pose().translate(-cx, -cy, 0.0F);
        } else {
            g.pose().translate(0.0F, riseY, 0.0F);
        }

        // Layered shadow + warm paper body
        SafeguardsPopupScreen.drawRoundedRect(g, cardX - 2, cardY + 3, cardW + 4, cardH + 2, SafeguardsPopupScreen.applyAlpha(0x14000000, alpha));
        SafeguardsPopupScreen.drawRoundedRect(g, cardX - 1, cardY + 2, cardW + 2, cardH + 1, SafeguardsPopupScreen.applyAlpha(0x1E000000, alpha));
        SafeguardsPopupScreen.drawRoundedRect(g, cardX, cardY, cardW, cardH, SafeguardsPopupScreen.applyAlpha(BORDER, alpha));
        SafeguardsPopupScreen.drawRoundedRect(g, cardX + 1, cardY + 1, cardW - 2, cardH - 2, SafeguardsPopupScreen.applyAlpha(PANEL_BG, alpha));

        // Header bar
        SafeguardsPopupScreen.drawTopRoundedRect(g, cardX + 1, cardY + 1, cardW - 2, 25, SafeguardsPopupScreen.applyAlpha(HEADER_BG, alpha));
        g.fill(cardX + 1, cardY + 26, cardX + cardW - 1, cardY + 27, SafeguardsPopupScreen.applyAlpha(HEADER_DIVIDER, alpha));
        SafeguardsPopupScreen.drawBrandMark(g, cardX + padX, cardY + 8, SafeguardsPopupScreen.applyAlpha(ACCENT, alpha));
        g.drawString(font, "GT:ALIGNMENT", cardX + padX + 13, cardY + 9, SafeguardsPopupScreen.applyAlpha(BRAND_COLOR, alpha), false);

        closeBtnX = cardX + cardW - 20;
        closeBtnY = cardY + 6;
        if (hit(mx, my, closeBtnX, closeBtnY, closeBtnSize, closeBtnSize)) {
            SafeguardsPopupScreen.drawRoundedRect(g, closeBtnX, closeBtnY, closeBtnSize, closeBtnSize, SafeguardsPopupScreen.applyAlpha(0xFFE4E1D6, alpha));
        }
        g.drawString(font, "\u00d7", closeBtnX + 4, closeBtnY + 3, SafeguardsPopupScreen.applyAlpha(MUTED_COLOR, alpha), false);

        String meta = "BILLING & RETENTION";
        int metaW = Mth.ceil(font.width(meta) * 0.72F);
        g.pose().pushPose();
        g.pose().translate(closeBtnX - 6 - metaW, cardY + 10, 0.0F);
        g.pose().scale(0.72F, 0.72F, 1.0F);
        g.drawString(font, meta, 0, 0, SafeguardsPopupScreen.applyAlpha(MUTED_COLOR, alpha), false);
        g.pose().popPose();

        // Title
        int cursorY = cardY + 26 + 13;
        String title = Component.translatable("gui.gtalignment.cancel.title").getString();
        float titleScale = 1.15F;
        if (font.width(title) * titleScale > innerW) {
            titleScale = Math.max(0.84F, innerW / (float) Math.max(1, font.width(title)));
        }
        g.pose().pushPose();
        g.pose().translate(cardX + padX, cursorY, 0.0F);
        g.pose().scale(titleScale, titleScale, 1.0F);
        g.drawString(font, title, 0, 0, SafeguardsPopupScreen.applyAlpha(TITLE_COLOR, alpha), false);
        g.pose().popPose();
        cursorY += 16 + 4;

        // Subtitle
        for (FormattedCharSequence line : subLines) {
            g.pose().pushPose();
            g.pose().translate(cardX + padX, cursorY, 0.0F);
            g.pose().scale(subScale, subScale, 1.0F);
            g.drawString(font, line, 0, 0, SafeguardsPopupScreen.applyAlpha(BODY_COLOR, alpha), false);
            g.pose().popPose();
            cursorY += Mth.ceil(10.0F * subScale);
        }
        cursorY += 10;

        // 4 radio reasons
        for (int i = 0; i < 4; i++) {
            List<FormattedCharSequence> lines = wrappedReasons.get(i);
            int rowH = Math.max(10, Mth.ceil(lines.size() * 9.5F * reasonScale)) + 8;
            int rx = cardX + padX;
            reasonBounds[i][0] = rx;
            reasonBounds[i][1] = cursorY;
            reasonBounds[i][2] = innerW;
            reasonBounds[i][3] = rowH;

            boolean isSelected = selectedReason == i;
            boolean isHover = hit(mx, my, rx, cursorY, innerW, rowH);
            int bg = isSelected ? 0xFFF7ECE7 : (isHover ? RADIO_BG_HOVER : RADIO_BG);
            int border = isSelected ? ACCENT : RADIO_BORDER;
            SafeguardsPopupScreen.drawRoundedRect(g, rx, cursorY, innerW, rowH, SafeguardsPopupScreen.applyAlpha(border, alpha));
            SafeguardsPopupScreen.drawRoundedRect(g, rx + 1, cursorY + 1, innerW - 2, rowH - 2, SafeguardsPopupScreen.applyAlpha(bg, alpha));

            // Radio circle indicator
            int bx = rx + 6;
            int by = cursorY + (rowH - 9) / 2;
            SafeguardsPopupScreen.drawRoundedRect(g, bx, by, 9, 9, SafeguardsPopupScreen.applyAlpha(isSelected ? ACCENT : RADIO_BORDER, alpha));
            SafeguardsPopupScreen.drawRoundedRect(g, bx + 1, by + 1, 7, 7, SafeguardsPopupScreen.applyAlpha(0xFFFFFFFF, alpha));
            if (isSelected) {
                g.fill(bx + 2, by + 2, bx + 7, by + 7, SafeguardsPopupScreen.applyAlpha(ACCENT, alpha));
            }

            float ly = cursorY + 4.5F;
            for (FormattedCharSequence line : lines) {
                g.pose().pushPose();
                g.pose().translate(rx + 20, ly, 0.0F);
                g.pose().scale(reasonScale, reasonScale, 1.0F);
                g.drawString(font, line, 0, 0, SafeguardsPopupScreen.applyAlpha(BODY_COLOR, alpha), false);
                g.pose().popPose();
                ly += 9.5F * reasonScale;
            }
            cursorY += rowH + 5;
        }

        // Divider
        cursorY += 4;
        g.fill(cardX + padX, cursorY, cardX + cardW - padX, cursorY + 1, SafeguardsPopupScreen.applyAlpha(DIVIDER, alpha));
        cursorY += 10;

        // 1. Giant bright terracotta retention button (dark pattern!)
        keepBtnX = cardX + padX;
        keepBtnY = cursorY;
        keepBtnW = innerW;
        boolean keepHover = hit(mx, my, keepBtnX, keepBtnY, keepBtnW, keepBtnH);
        SafeguardsPopupScreen.drawRoundedRect(
            g,
            keepBtnX,
            keepBtnY,
            keepBtnW,
            keepBtnH,
            SafeguardsPopupScreen.applyAlpha(keepHover ? ACCENT_HOVER : ACCENT, alpha)
        );
        String keepLabel = Component.translatable("gui.gtalignment.cancel.keep_btn").getString();
        float keepScale = font.width(keepLabel) + 16 > keepBtnW
            ? Math.max(0.75F, (keepBtnW - 16) / (float) Math.max(1, font.width(keepLabel)))
            : 1.0F;
        int kx = keepBtnX + (keepBtnW - Mth.ceil(font.width(keepLabel) * keepScale)) / 2;
        int ky = keepBtnY + (keepBtnH - Mth.ceil(font.lineHeight * keepScale)) / 2 + 1;
        g.pose().pushPose();
        g.pose().translate(kx, ky, 0.0F);
        g.pose().scale(keepScale, keepScale, 1.0F);
        g.drawString(font, keepLabel, 0, 0, SafeguardsPopupScreen.applyAlpha(0xFFFFFFFF, alpha), false);
        g.pose().popPose();
        cursorY += keepBtnH + 9;

        // 2. Tiny low-contrast bottom-right cancel button (requires picking 1 reason)
        String cancelLabel = Component.translatable("gui.gtalignment.cancel.confirm_btn").getString();
        float cancelScale = 0.72F;
        cancelBtnW = Mth.ceil(font.width(cancelLabel) * cancelScale) + 14;
        cancelBtnX = cardX + cardW - padX - cancelBtnW;
        cancelBtnY = cursorY;
        boolean cancelEnabled = selectedReason >= 0;
        boolean cancelHover = cancelEnabled && hit(mx, my, cancelBtnX, cancelBtnY, cancelBtnW, cancelBtnH);

        SafeguardsPopupScreen.drawRoundedRect(
            g,
            cancelBtnX,
            cancelBtnY,
            cancelBtnW,
            cancelBtnH,
            SafeguardsPopupScreen.applyAlpha(cancelEnabled ? CANCEL_BTN_BORDER : 0xFFE3E0D6, alpha)
        );
        SafeguardsPopupScreen.drawRoundedRect(
            g,
            cancelBtnX + 1,
            cancelBtnY + 1,
            cancelBtnW - 2,
            cancelBtnH - 2,
            SafeguardsPopupScreen.applyAlpha(cancelHover ? CANCEL_BTN_BG_HOVER : CANCEL_BTN_BG, alpha)
        );
        int cx = cancelBtnX + 7;
        int cy = cancelBtnY + 4;
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0.0F);
        g.pose().scale(cancelScale, cancelScale, 1.0F);
        g.drawString(
            font,
            cancelLabel,
            0,
            0,
            SafeguardsPopupScreen.applyAlpha(cancelEnabled ? CANCEL_BTN_TEXT : CANCEL_BTN_DISABLED_TEXT, alpha),
            false
        );
        g.pose().popPose();

        g.pose().popPose();
    }
}
