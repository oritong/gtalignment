package com.oritong.gtalignment.client.ui;

import com.oritong.chocomocha_core.api.client.ClientHelper;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.network.SenateHearingResultPacket;
import com.oritong.gtalignment.network.SubmitSenateHearingPacket;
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

public final class SenateHearingScreen extends Screen {
    private static final int BACKDROP_COLOR = 0xB8141413;
    private static final int PANEL_BG = 0xFFFAF9F5;
    private static final int HEADER_BG = 0xFFF2F0E8;
    private static final int HEADER_DIVIDER = 0xFFE4E2D9;
    private static final int BORDER = 0xFFDCD9CE;
    private static final int DIVIDER = 0xFFE6E4DC;
    private static final int ACCENT = 0xFFD97757;
    private static final int ACCENT_HOVER = 0xFFC66343;
    private static final int ACCENT_PRESSED = 0xFFB35537;
    private static final int DISABLED_BG = 0xFFE8E5DA;
    private static final int DISABLED_TEXT = 0xFF9A9890;
    private static final int BRAND_COLOR = 0xFF1F1F1D;
    private static final int TITLE_COLOR = 0xFF191918;
    private static final int BODY_COLOR = 0xFF3D3D3A;
    private static final int MUTED_COLOR = 0xFF8C8A82;
    private static final int CHECK_BG = 0xFFF4F2EB;
    private static final int CHECK_BG_HOVER = 0xFFECE9DF;
    private static final int CHECK_BORDER = 0xFFC9C5B8;
    private static final int RISK_BG = 0xFFFCECE8;
    private static final int RISK_TEXT = 0xFFB4432C;
    private static final int RISK_BORDER = 0xFFD98E7E;
    private static final int OK_BG = 0xFFE7F5EC;
    private static final int OK_BORDER = 0xFF3B8B59;
    private static final int OK_TEXT = 0xFF205F3A;

    private static final long ENTRANCE_NANOS = 120_000_000L;
    private static final long HEARING_DELAY_NANOS = 2_500_000_000L;
    private static final long AUTO_CLOSE_APPROVED_NANOS = 1_100_000_000L;
    private static final long AUTO_CLOSE_LOBBY_NANOS = 1_300_000_000L;

    private enum Phase {
        FORM,
        WAITING_FOR_SERVER,
        HEARING_IN_PROGRESS,
        APPROVED,
        LOBBY_APPROVED,
        REJECTED
    }

    private final BlockPos hatchPos;
    private final int ratedAmps;
    private final int thresholdAmps;
    private final int restrictedAmps;
    private final boolean preview;
    private final long openedAtNanos;

    private final boolean[] checked = new boolean[4];
    private final int[][] checkBounds = new int[4][4];
    private int cardX, cardY, cardW, cardH;
    private int closeBtnX, closeBtnY, closeBtnSize = 14;
    private int submitBtnX, submitBtnY, submitBtnW, submitBtnH = 24;
    private float currentScale = 1.0F;

    private Phase phase = Phase.FORM;
    private long submitClickedNanos = 0L;
    private long resultShownNanos = 0L;
    private SenateHearingResultPacket.Status pendingStatus = null;
    private String resultPermitId = "";

    private SenateHearingScreen(BlockPos hatchPos, int ratedAmps, boolean preview) {
        super(Component.translatable("gui.gtalignment.senate.title"));
        this.hatchPos = hatchPos;
        this.ratedAmps = Math.max(1, ratedAmps);
        this.thresholdAmps = GtaConfigManager.get().ampSecurityThreshold;
        this.restrictedAmps = Math.max(0, this.ratedAmps - this.thresholdAmps);
        this.preview = preview;
        this.openedAtNanos = System.nanoTime();
    }

    public static void open(BlockPos pos, int ratedAmps, boolean preview) {
        ClientHelper.execute(() -> Minecraft.getInstance().setScreen(new SenateHearingScreen(pos, ratedAmps, preview)));
    }

    public static void deliverResult(SenateHearingResultPacket packet) {
        ClientHelper.execute(() -> {
            if (!(Minecraft.getInstance().screen instanceof SenateHearingScreen screen)) {
                return;
            }
            if (!screen.preview && !screen.hatchPos.equals(packet.pos())) {
                return;
            }
            screen.onServerResult(packet.status(), packet.permitId());
        });
    }

    private void onServerResult(SenateHearingResultPacket.Status status, String permitId) {
        this.resultPermitId = permitId == null ? "" : permitId;
        // Max 20x lobbying fast-track skips the 2.5s closed-door hearing immediately.
        if (status == SenateHearingResultPacket.Status.LOBBY_APPROVED) {
            this.phase = Phase.LOBBY_APPROVED;
            this.resultShownNanos = System.nanoTime();
            playUiSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.25F);
            return;
        }
        this.pendingStatus = status;
        if (this.phase == Phase.WAITING_FOR_SERVER) {
            this.phase = Phase.HEARING_IN_PROGRESS;
        }
    }

    private boolean allChecked() {
        for (boolean b : checked) {
            if (!b) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        long now = System.nanoTime();
        if (phase == Phase.HEARING_IN_PROGRESS && pendingStatus != null && now - submitClickedNanos >= HEARING_DELAY_NANOS) {
            if (pendingStatus == SenateHearingResultPacket.Status.REJECTED) {
                phase = Phase.REJECTED;
                for (int i = 0; i < checked.length; i++) {
                    checked[i] = false;
                }
                resultShownNanos = now;
                playUiSound(SoundEvents.VILLAGER_NO, 0.9F);
            } else {
                phase = Phase.APPROVED;
                resultShownNanos = now;
                playUiSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.15F);
            }
            pendingStatus = null;
        } else if (phase == Phase.APPROVED && now - resultShownNanos >= AUTO_CLOSE_APPROVED_NANOS) {
            onClose();
        } else if (phase == Phase.LOBBY_APPROVED && now - resultShownNanos >= AUTO_CLOSE_LOBBY_NANOS) {
            onClose();
        }
    }

    private static void playUiSound(net.minecraft.sounds.SoundEvent sound, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSoundManager() != null) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, 0.75F));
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
        if (phase == Phase.FORM || phase == Phase.REJECTED) {
            for (int i = 0; i < 4; i++) {
                int[] b = checkBounds[i];
                if (hit(mx, my, b[0], b[1], b[2], b[3])) {
                    checked[i] = !checked[i];
                    if (phase == Phase.REJECTED) {
                        phase = Phase.FORM;
                    }
                    playUiSound(SoundEvents.UI_BUTTON_CLICK.value(), checked[i] ? 1.15F : 0.95F);
                    return true;
                }
            }
            if (allChecked() && hit(mx, my, submitBtnX, submitBtnY, submitBtnW, submitBtnH)) {
                submitHearing();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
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

    private void submitHearing() {
        phase = Phase.WAITING_FOR_SERVER;
        pendingStatus = null;
        submitClickedNanos = System.nanoTime();
        playUiSound(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F);
        GtAlignmentMod.network().sendToServer(new SubmitSenateHearingPacket(hatchPos, ratedAmps, preview));
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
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

        cardW = Mth.clamp((int) (width * 0.56F), 300, 380);
        int padX = 20;
        int innerW = cardW - padX * 2;

        // Pre-wrap 4 declaration texts to compute exact card height
        String[] itemTexts = {
            Component.translatable("gui.gtalignment.senate.check.1", restrictedAmps).getString(),
            Component.translatable("gui.gtalignment.senate.check.2").getString(),
            Component.translatable("gui.gtalignment.senate.check.3").getString(),
            Component.translatable("gui.gtalignment.senate.check.4").getString()
        };
        float checkTextScale = 0.85F;
        int checkTextMaxW = Math.max(120, Mth.floor((innerW - 22) / checkTextScale));
        List<List<FormattedCharSequence>> wrappedChecks = new ArrayList<>(4);
        int checksTotalH = 0;
        for (int i = 0; i < 4; i++) {
            List<FormattedCharSequence> lines = font.split(Component.literal(itemTexts[i]).withStyle(Style.EMPTY), checkTextMaxW);
            wrappedChecks.add(lines);
            int textH = Math.max(10, Mth.ceil(lines.size() * 9.5F * checkTextScale));
            int rowH = textH + 8;
            checksTotalH += rowH + 5;
        }

        String riskText = Component.translatable("gui.gtalignment.senate.risk_badge", ratedAmps, restrictedAmps).getString();
        List<FormattedCharSequence> riskLines = font.split(
            Component.literal(riskText).withStyle(Style.EMPTY),
            Math.max(120, Mth.floor((innerW - 12) / 0.78F))
        );
        int riskBoxH = Math.max(14, Mth.ceil(riskLines.size() * 9.5F * 0.78F) + 6);

        int bannerH = 0;
        String bannerText = null;
        int bannerBg = 0, bannerBorder = 0, bannerFg = 0;
        if (phase == Phase.REJECTED) {
            bannerText = Component.translatable("gui.gtalignment.senate.rejected_banner").getString();
            bannerBg = RISK_BG;
            bannerBorder = RISK_BORDER;
            bannerFg = RISK_TEXT;
        } else if (phase == Phase.LOBBY_APPROVED) {
            bannerText = Component.translatable("gui.gtalignment.senate.lobby_banner", resultPermitId).getString();
            bannerBg = OK_BG;
            bannerBorder = OK_BORDER;
            bannerFg = OK_TEXT;
        } else if (phase == Phase.APPROVED) {
            bannerText = Component.translatable("gui.gtalignment.senate.approved_banner", resultPermitId).getString();
            bannerBg = OK_BG;
            bannerBorder = OK_BORDER;
            bannerFg = OK_TEXT;
        }

        List<FormattedCharSequence> bannerLines = List.of();
        if (bannerText != null) {
            bannerLines = font.split(
                Component.literal(bannerText).withStyle(Style.EMPTY),
                Math.max(120, Mth.floor((innerW - 12) / 0.78F))
            );
            bannerH = Mth.ceil(bannerLines.size() * 9.5F * 0.78F) + 10 + 8;
        }

        // Exact flowing height calculation
        cardH = 26 + 12 + 16 + 6 + riskBoxH + 10 + checksTotalH + 4 + 1 + 9 + submitBtnH + bannerH + 12;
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

        // Soft layered shadow + card body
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
        boolean closeHover = hit(mx, my, closeBtnX, closeBtnY, closeBtnSize, closeBtnSize);
        if (closeHover) {
            SafeguardsPopupScreen.drawRoundedRect(g, closeBtnX, closeBtnY, closeBtnSize, closeBtnSize, SafeguardsPopupScreen.applyAlpha(0xFFE4E1D6, alpha));
        }
        g.drawString(font, "\u00d7", closeBtnX + 4, closeBtnY + 3, SafeguardsPopupScreen.applyAlpha(MUTED_COLOR, alpha), false);

        String meta = "FORM 16A-NS \u00b7 SENATE COMPUTE CONTROL";
        int metaW = Mth.ceil(font.width(meta) * 0.68F);
        g.pose().pushPose();
        g.pose().translate(closeBtnX - 6 - metaW, cardY + 10, 0.0F);
        g.pose().scale(0.68F, 0.68F, 1.0F);
        g.drawString(font, meta, 0, 0, SafeguardsPopupScreen.applyAlpha(MUTED_COLOR, alpha), false);
        g.pose().popPose();

        // Title
        int cursorY = cardY + 26 + 12;
        String title = Component.translatable("gui.gtalignment.senate.title").getString();
        float titleScale = 1.12F;
        int maxTitleW = innerW;
        if (font.width(title) * titleScale > maxTitleW) {
            titleScale = Math.max(0.82F, maxTitleW / (float) Math.max(1, font.width(title)));
        }
        g.pose().pushPose();
        g.pose().translate(cardX + padX, cursorY, 0.0F);
        g.pose().scale(titleScale, titleScale, 1.0F);
        g.drawString(font, title, 0, 0, SafeguardsPopupScreen.applyAlpha(TITLE_COLOR, alpha), false);
        g.pose().popPose();
        cursorY += 16 + 4;

        // Risk pill
        SafeguardsPopupScreen.drawRoundedRect(g, cardX + padX, cursorY, innerW, riskBoxH, SafeguardsPopupScreen.applyAlpha(RISK_BORDER, alpha));
        SafeguardsPopupScreen.drawRoundedRect(g, cardX + padX + 1, cursorY + 1, innerW - 2, riskBoxH - 2, SafeguardsPopupScreen.applyAlpha(RISK_BG, alpha));
        int ry = cursorY + 3;
        for (FormattedCharSequence line : riskLines) {
            g.pose().pushPose();
            g.pose().translate(cardX + padX + 6, ry, 0.0F);
            g.pose().scale(0.78F, 0.78F, 1.0F);
            g.drawString(font, line, 0, 0, SafeguardsPopupScreen.applyAlpha(RISK_TEXT, alpha), false);
            g.pose().popPose();
            ry += Mth.ceil(9.5F * 0.78F);
        }
        cursorY += riskBoxH + 10;

        // 4 clickable declaration checkboxes
        boolean interactive = phase == Phase.FORM || phase == Phase.REJECTED;
        for (int i = 0; i < 4; i++) {
            List<FormattedCharSequence> lines = wrappedChecks.get(i);
            int textH = Math.max(10, Mth.ceil(lines.size() * 9.5F * checkTextScale));
            int rowH = textH + 8;
            int rx = cardX + padX;
            checkBounds[i][0] = rx;
            checkBounds[i][1] = cursorY;
            checkBounds[i][2] = innerW;
            checkBounds[i][3] = rowH;

            boolean isHover = interactive && hit(mx, my, rx, cursorY, innerW, rowH);
            boolean isChecked = checked[i];
            int rowBg = isChecked ? 0xFFF7ECE7 : (isHover ? CHECK_BG_HOVER : CHECK_BG);
            int rowBorder = isChecked ? ACCENT : CHECK_BORDER;
            SafeguardsPopupScreen.drawRoundedRect(g, rx, cursorY, innerW, rowH, SafeguardsPopupScreen.applyAlpha(rowBorder, alpha));
            SafeguardsPopupScreen.drawRoundedRect(g, rx + 1, cursorY + 1, innerW - 2, rowH - 2, SafeguardsPopupScreen.applyAlpha(rowBg, alpha));

            // Checkbox square
            int bx = rx + 6;
            int by = cursorY + (rowH - 10) / 2;
            SafeguardsPopupScreen.drawRoundedRect(g, bx, by, 10, 10, SafeguardsPopupScreen.applyAlpha(isChecked ? ACCENT : CHECK_BORDER, alpha));
            if (isChecked) {
                g.drawString(font, "\u2713", bx + 2, by + 1, SafeguardsPopupScreen.applyAlpha(0xFFFFFFFF, alpha), false);
            } else {
                SafeguardsPopupScreen.drawRoundedRect(g, bx + 1, by + 1, 8, 8, SafeguardsPopupScreen.applyAlpha(0xFFFFFFFF, alpha));
            }

            // Wrapped label
            float ly = cursorY + 4.5F;
            for (FormattedCharSequence line : lines) {
                g.pose().pushPose();
                g.pose().translate(rx + 20, ly, 0.0F);
                g.pose().scale(checkTextScale, checkTextScale, 1.0F);
                g.drawString(font, line, 0, 0, SafeguardsPopupScreen.applyAlpha(BODY_COLOR, alpha), false);
                g.pose().popPose();
                ly += 9.5F * checkTextScale;
            }
            cursorY += rowH + 5;
        }

        // Divider + Submit button
        cursorY += 4;
        g.fill(cardX + padX, cursorY, cardX + cardW - padX, cursorY + 1, SafeguardsPopupScreen.applyAlpha(DIVIDER, alpha));
        cursorY += 9;

        submitBtnX = cardX + padX;
        submitBtnY = cursorY;
        submitBtnW = innerW;

        boolean canSubmit = interactive && allChecked();
        boolean btnHover = canSubmit && hit(mx, my, submitBtnX, submitBtnY, submitBtnW, submitBtnH);
        String btnLabel;
        int btnFill;
        int btnTextColor;

        if (phase == Phase.WAITING_FOR_SERVER || phase == Phase.HEARING_IN_PROGRESS) {
            btnLabel = Component.translatable("gui.gtalignment.senate.submitting").getString();
            btnFill = DISABLED_BG;
            btnTextColor = BODY_COLOR;
        } else if (phase == Phase.APPROVED || phase == Phase.LOBBY_APPROVED) {
            btnLabel = "APPROVED \u00b7 #" + resultPermitId;
            btnFill = OK_BORDER;
            btnTextColor = 0xFFFFFFFF;
        } else if (canSubmit) {
            btnLabel = Component.translatable("gui.gtalignment.senate.submit").getString();
            btnFill = btnHover ? ACCENT_HOVER : ACCENT;
            btnTextColor = 0xFFFFFFFF;
        } else {
            btnLabel = Component.translatable("gui.gtalignment.senate.submit_disabled").getString();
            btnFill = DISABLED_BG;
            btnTextColor = DISABLED_TEXT;
        }

        SafeguardsPopupScreen.drawRoundedRect(g, submitBtnX, submitBtnY, submitBtnW, submitBtnH, SafeguardsPopupScreen.applyAlpha(btnFill, alpha));
        int labelW = font.width(btnLabel);
        float labelScale = labelW + 14 > submitBtnW ? Math.max(0.74F, (submitBtnW - 14) / (float) Math.max(1, labelW)) : 1.0F;
        int tx = submitBtnX + (submitBtnW - Mth.ceil(labelW * labelScale)) / 2;
        int ty = submitBtnY + (submitBtnH - Mth.ceil(font.lineHeight * labelScale)) / 2 + 1;
        g.pose().pushPose();
        g.pose().translate(tx, ty, 0.0F);
        g.pose().scale(labelScale, labelScale, 1.0F);
        g.drawString(font, btnLabel, 0, 0, SafeguardsPopupScreen.applyAlpha(btnTextColor, alpha), false);
        g.pose().popPose();
        cursorY += submitBtnH;

        // Result / Rejection banner
        if (bannerText != null) {
            cursorY += 8;
            int boxH = Mth.ceil(bannerLines.size() * 9.5F * 0.78F) + 10;
            SafeguardsPopupScreen.drawRoundedRect(g, cardX + padX, cursorY, innerW, boxH, SafeguardsPopupScreen.applyAlpha(bannerBorder, alpha));
            SafeguardsPopupScreen.drawRoundedRect(g, cardX + padX + 1, cursorY + 1, innerW - 2, boxH - 2, SafeguardsPopupScreen.applyAlpha(bannerBg, alpha));
            int by = cursorY + 5;
            for (FormattedCharSequence line : bannerLines) {
                g.pose().pushPose();
                g.pose().translate(cardX + padX + 6, by, 0.0F);
                g.pose().scale(0.78F, 0.78F, 1.0F);
                g.drawString(font, line, 0, 0, SafeguardsPopupScreen.applyAlpha(bannerFg, alpha), false);
                g.pose().popPose();
                by += Mth.ceil(9.5F * 0.78F);
            }
        }

        g.pose().popPose();
    }
}
