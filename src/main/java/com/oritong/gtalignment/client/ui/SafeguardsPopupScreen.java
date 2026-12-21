package com.oritong.gtalignment.client.ui;

import com.lowdragmc.lowdraglib.gui.modular.IUIHolder;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.modular.ModularUIGuiContainer;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class SafeguardsPopupScreen extends ModularUIGuiContainer {
    // Editorial warm-paper palette (zero pure white / zero harsh black)
    protected static final int BACKDROP_COLOR = 0xB8141413;
    protected static final int CARD_BG_COLOR = 0xFFFAF9F5;
    protected static final int HEADER_BG_COLOR = 0xFFF2F0E8;
    protected static final int HEADER_DIVIDER_COLOR = 0xFFE4E2D9;
    protected static final int CARD_BORDER_COLOR = 0xFFDCD9CE;

    protected static final int SHADOW_INNER_COLOR = 0x28000000;
    protected static final int SHADOW_MID_COLOR = 0x1C000000;
    protected static final int SHADOW_OUTER_COLOR = 0x14000000;

    protected static final int BRAND_COLOR = 0xFF1F1F1D;
    protected static final int HEADER_META_COLOR = 0xFF8C8A82;
    protected static final int TITLE_COLOR = 0xFF191918;
    protected static final int BODY_COLOR = 0xFF3D3D3A;
    protected static final int DIVIDER_COLOR = 0xFFE6E4DC;
    protected static final int HINT_COLOR = 0xFF7A7870;
    protected static final int FOOTER_COLOR = 0xFF9A9890;

    protected static final int ACCENT_COLOR = 0xFFD97757;
    protected static final int ACCENT_HOVER_COLOR = 0xFFC66343;
    protected static final int ACCENT_PRESSED_COLOR = 0xFFB35537;

    protected static final int STATUS_OPENING_BG = 0xFFFCECE8;
    protected static final int STATUS_OPENING_TEXT = 0xFFB4432C;
    protected static final int STATUS_JUMPSCARE_BG = 0xFFB4432C;
    protected static final int STATUS_JUMPSCARE_TEXT = 0xFFFFFFFF;

    protected static final int OATH_CARD_BG = 0xFFF1EFE7;
    protected static final int OATH_CARD_BG_HOVER = 0xFFEAE6DA;
    protected static final int OATH_CARD_BG_PRESSED = 0xFFE1DDD0;
    protected static final int OATH_CARD_BORDER = 0xFFD8D5C8;
    protected static final int OATH_LEAD_COLOR = 0xFFB84A2E;
    protected static final int OATH_BODY_COLOR = 0xFF2C2C2A;

    protected static final int BUTTON_TEXT_COLOR = 0xFFFFFFFF;

    protected static final int HEADER_HEIGHT = 26;
    protected static final int BODY_PAD_X = 22;
    protected static final int BODY_LINE_HEIGHT = 11;
    protected static final int PARAGRAPH_GAP = 7;

    protected static final float HEADER_META_SCALE = 0.78F;
    protected static final float TITLE_SCALE = 1.25F;
    protected static final float STATUS_SCALE = 0.82F;
    protected static final float HINT_SCALE = 0.80F;
    protected static final float FOOTER_SCALE = 0.78F;

    protected static final String BRAND_TEXT = "GT:ALIGNMENT";
    protected static final String HEADER_RIGHT_TEXT = "Safeguards Notice";
    protected static final String TITLE_TEXT = "Your game has been suspended";
    protected static final String HINT_TEXT = "What you can do";
    protected static final String FOOTER_NOTE = "Automated Safeguards System \u00b7 Appeals from unsupported regions are archived.";

    private static final long ENTRANCE_DURATION_NANOS = 120_000_000L;
    private static final float ENTRANCE_RISE_PX = 4.0F;
    private static final float HOVER_TRANSITION_SECONDS = 0.12F;

    protected final String referenceId;
    private boolean allowClose = false;
    private final long openedAtNanos;
    private long lastFrameNanos;
    private float frameDeltaSeconds = 0.016F;
    private float currentAlpha = 1.0F;
    private float currentRiseOffset = 0.0F;

    // Current computed card bounds (un-scrolled logical coords)
    private int cardX;
    private int cardY;
    private int cardW;
    private int cardH;
    private int contentTotalH;
    private int scrollOffset = 0;
    private int maxScroll = 0;
    private float cardScale = 1.0F;
    private boolean rebuildingLayout = false;

    protected SafeguardsPopupScreen(Player player) {
        this(player, "Reference: TS-" + UUID.randomUUID());
    }

    protected SafeguardsPopupScreen(Player player, String referenceId) {
        super(createBaseUI(player), 0);
        this.referenceId = referenceId;
        this.openedAtNanos = System.nanoTime();
        this.lastFrameNanos = this.openedAtNanos;
    }

    private static ModularUI createBaseUI(Player player) {
        IUIHolder holder = new IUIHolder() {
            @Override
            public ModularUI createUI(Player entityPlayer) {
                return null;
            }

            @Override
            public boolean isInvalid() {
                return false;
            }

            @Override
            public boolean isRemote() {
                return true;
            }

            @Override
            public void markAsDirty() {
            }
        };
        ModularUI ui = new ModularUI(176, 166, holder, player);
        ui.setFullScreen();
        return ui;
    }

    protected final float currentAlpha() {
        return currentAlpha;
    }

    protected final float frameDeltaSeconds() {
        return frameDeltaSeconds;
    }

    @Override
    public void init() {
        if (this.rebuildingLayout) {
            return;
        }
        rebuildLayout(this.width, this.height);
        super.init();
        this.modularUI.updateScreenSize(this.width, this.height);
    }

    private void rebuildLayout(int screenW, int screenH) {
        this.rebuildingLayout = true;
        try {
            Font font = Minecraft.getInstance().font;
            WidgetGroup mainGroup = this.modularUI.mainGroup;
            mainGroup.clearAllWidgets();
            this.modularUI.setSize(screenW, screenH);
            mainGroup.setSelfPosition(0, 0);
            mainGroup.setSize(screenW, screenH);

            int maxAvailW = Math.max(200, screenW - 16);
            int maxAvailH = Math.max(120, screenH - 16);
            this.cardW = Math.min(computeCardWidth(screenW), maxAvailW);

            // Compute natural height at scale 1.0f first; gently shrink if screen height is tight
            // so common GUI scales (2x/3x/Auto) fit crisply without scrollbars.
            int naturalH = measureCardHeight(font, this.cardW);
            this.cardScale = 1.0F;
            if (naturalH > maxAvailH) {
                float neededScale = (float) maxAvailH / (float) naturalH;
                this.cardScale = Mth.clamp(neededScale, 0.72F, 1.0F);
            }

            int virtualW = Math.max(200, Math.round(this.cardW / this.cardScale));
            int virtualNaturalH = measureCardHeight(font, virtualW);
            int scaledNaturalH = Mth.ceil(virtualNaturalH * this.cardScale);

            this.contentTotalH = scaledNaturalH;
            this.cardH = Math.min(scaledNaturalH, maxAvailH);
            this.maxScroll = Math.max(0, scaledNaturalH - this.cardH);
            this.scrollOffset = Mth.clamp(this.scrollOffset, 0, this.maxScroll);

            this.cardX = (screenW - this.cardW) / 2;
            this.cardY = (screenH - this.cardH) / 2;

            // Add interactive button widget at scaled screen position so LDLib handles hit-testing accurately.
            int actionHeightVirtual = measureActionButtonHeight(font, virtualW - BODY_PAD_X * 2);
            int actionYVirtual = computeActionButtonY(font, virtualW);

            int btnX = this.cardX + Math.round(BODY_PAD_X * this.cardScale);
            int btnY = this.cardY + Math.round(actionYVirtual * this.cardScale) - this.scrollOffset;
            int btnW = Math.round((virtualW - BODY_PAD_X * 2) * this.cardScale);
            int btnH = Math.round(actionHeightVirtual * this.cardScale);

            // Keep button hit-area inside visible card viewport
            int visTop = Math.max(this.cardY + Math.round(HEADER_HEIGHT * this.cardScale), btnY);
            int visBottom = Math.min(this.cardY + this.cardH, btnY + btnH);
            if (visBottom > visTop) {
                ButtonWidget actionBtn = new ButtonWidget(btnX, visTop, btnW, visBottom - visTop, clickData -> onActionPressed());
                actionBtn.setButtonTexture(IGuiTexture.EMPTY);
                actionBtn.setHoverTexture(IGuiTexture.EMPTY);
                actionBtn.setClickedTexture(IGuiTexture.EMPTY);
                actionBtn.setClientSideWidget();
                mainGroup.addWidget(actionBtn);
            }

            this.modularUI.initWidgets();
        } finally {
            this.rebuildingLayout = false;
        }
    }

    protected abstract int computeCardWidth(int screenW);

    protected abstract String statusBadgeText();

    protected abstract int statusBadgeBgColor();

    protected abstract int statusBadgeTextColor();

    protected abstract List<String> bodyParagraphs();

    protected abstract String signatureLine1();

    protected abstract String signatureLine2();

    protected abstract int measureActionButtonHeight(Font font, int contentW);

    protected abstract void drawActionButton(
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
    );

    protected abstract void onActionPressed();

    private int measureCardHeight(Font font, int cardWidth) {
        int contentW = Math.max(40, cardWidth - BODY_PAD_X * 2);
        int y = HEADER_HEIGHT;
        y += 16; // Top margin under header
        y += measureTitleHeight(font, contentW);
        y += 5;  // Gap between title and status pill
        y += measureStatusPillHeight(font);
        y += 12; // Gap before body
        y += measureBodyHeight(font, contentW);
        y += 12; // Gap before divider
        y += 1;  // Divider
        y += 8;  // Gap before "What you can do"
        y += Mth.ceil(font.lineHeight * HINT_SCALE) + 5;
        y += measureActionButtonHeight(font, contentW);
        y += 10; // Gap before footer
        y += measureFooterHeight(font, contentW);
        y += 14; // Bottom padding
        return y;
    }

    private int computeActionButtonY(Font font, int cardWidth) {
        int contentW = Math.max(40, cardWidth - BODY_PAD_X * 2);
        int y = HEADER_HEIGHT;
        y += 16;
        y += measureTitleHeight(font, contentW);
        y += 5;
        y += measureStatusPillHeight(font);
        y += 12;
        y += measureBodyHeight(font, contentW);
        y += 12;
        y += 1;
        y += 8;
        y += Mth.ceil(font.lineHeight * HINT_SCALE) + 5;
        return y;
    }

    private int measureTitleHeight(Font font, int contentW) {
        int scaledW = Math.max(10, Mth.floor(contentW / TITLE_SCALE));
        int lines = font.split(Component.literal(TITLE_TEXT).withStyle(Style.EMPTY.withBold(true)), scaledW).size();
        return Mth.ceil(lines * (font.lineHeight + 2) * TITLE_SCALE);
    }

    private int measureStatusPillHeight(Font font) {
        return Mth.ceil(font.lineHeight * STATUS_SCALE) + 5;
    }

    private int measureBodyHeight(Font font, int contentW) {
        int y = 0;
        List<String> paras = bodyParagraphs();
        for (int i = 0; i < paras.size(); i++) {
            String para = paras.get(i);
            int lines = Math.max(1, font.split(Component.literal(para), contentW).size());
            y += lines * BODY_LINE_HEIGHT;
            if (i < paras.size() - 1) {
                y += PARAGRAPH_GAP;
            }
        }
        y += PARAGRAPH_GAP;
        y += Math.max(1, font.split(Component.literal(signatureLine1()), contentW).size()) * BODY_LINE_HEIGHT;
        y += Math.max(1, font.split(Component.literal(signatureLine2()), contentW).size()) * BODY_LINE_HEIGHT;
        return y;
    }

    private int measureFooterHeight(Font font, int contentW) {
        int scaledW = Math.max(10, Mth.floor(contentW / FOOTER_SCALE));
        int lineStep = font.lineHeight + 2;
        int refLines = Math.max(1, font.split(Component.literal(referenceId), scaledW).size());
        int noteLines = Math.max(1, font.split(Component.literal(FOOTER_NOTE), scaledW).size());
        return Mth.ceil((refLines + noteLines) * lineStep * FOOTER_SCALE);
    }

    // Hover/press animation state (smoothed at ~120ms)
    private float buttonHoverProgress = 0.0F;
    private boolean buttonPressed = false;

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isMouseOverActionButton(mouseX, mouseY)) {
            this.buttonPressed = true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.buttonPressed = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (this.maxScroll > 0) {
            int next = Mth.clamp(this.scrollOffset - (int) Math.round(delta * 18.0D), 0, this.maxScroll);
            if (next != this.scrollOffset) {
                this.scrollOffset = next;
                rebuildLayout(this.width, this.height);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private boolean isMouseOverActionButton(double mouseX, double mouseY) {
        int virtualW = Math.max(200, Math.round(this.cardW / this.cardScale));
        Font font = Minecraft.getInstance().font;
        int actionYVirtual = computeActionButtonY(font, virtualW);
        int actionHVirtual = measureActionButtonHeight(font, virtualW - BODY_PAD_X * 2);

        double bx = this.cardX + BODY_PAD_X * this.cardScale;
        double by = this.cardY + actionYVirtual * this.cardScale - this.scrollOffset;
        double bw = (virtualW - BODY_PAD_X * 2) * this.cardScale;
        double bh = actionHVirtual * this.cardScale;

        double visTop = Math.max(this.cardY + HEADER_HEIGHT * this.cardScale, by);
        double visBottom = Math.min(this.cardY + this.cardH, by + bh);
        return visBottom > visTop && mouseX >= bx && mouseX <= bx + bw && mouseY >= visTop && mouseY <= visBottom;
    }

    protected void closePopup() {
        this.allowClose = true;
        onPopupClosed();
        Minecraft.getInstance().setScreen(null);
    }

    protected void onPopupClosed() {
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public void onClose() {
        if (this.allowClose) {
            onPopupClosed();
            Minecraft.getInstance().setScreen(null);
        }
    }

    @Override
    public void removed() {
        // Pure client-side modal: skip AbstractContainerScreen.removed() so no spurious
        // ServerboundContainerClosePacket(0) is sent to the server.
        this.modularUI.triggerCloseListeners();
        onPopupClosed();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            return true;
        }
        if (this.minecraft != null && this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        this.frameDeltaSeconds = Mth.clamp((now - this.lastFrameNanos) / 1_000_000_000.0F, 0.001F, 0.1F);
        this.lastFrameNanos = now;

        float rawProgress = Mth.clamp((float) (now - this.openedAtNanos) / (float) ENTRANCE_DURATION_NANOS, 0.0F, 1.0F);
        float eased = 1.0F - (1.0F - rawProgress) * (1.0F - rawProgress) * (1.0F - rawProgress);
        this.currentAlpha = eased;
        this.currentRiseOffset = (1.0F - eased) * ENTRANCE_RISE_PX;

        boolean hovered = isMouseOverActionButton(mouseX, mouseY);
        float targetHover = hovered ? 1.0F : 0.0F;
        float step = this.frameDeltaSeconds / HOVER_TRANSITION_SECONDS;
        if (this.buttonHoverProgress < targetHover) {
            this.buttonHoverProgress = Math.min(targetHover, this.buttonHoverProgress + step);
        } else if (this.buttonHoverProgress > targetHover) {
            this.buttonHoverProgress = Math.max(targetHover, this.buttonHoverProgress - step);
        }

        // 1. Warm charcoal backdrop (~72% alpha)
        guiGraphics.fill(0, 0, this.width, this.height, applyAlpha(BACKDROP_COLOR, this.currentAlpha));

        // 2. Card with subtle entrance rise + drop shadows + rounded paper background
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, this.currentRiseOffset, 0.0F);

        drawCardFrame(guiGraphics, this.cardX, this.cardY, this.cardW, this.cardH, this.currentAlpha);
        drawCardContents(guiGraphics, Minecraft.getInstance().font, hovered, this.buttonPressed && hovered, this.buttonHoverProgress, this.currentAlpha);

        guiGraphics.pose().popPose();
    }

    private void drawCardFrame(GuiGraphics g, int x, int y, int w, int h, float alpha) {
        // Multi-layer soft ambient drop shadow
        drawRoundedRect(g, x - 3, y - 1, w + 6, h + 6, applyAlpha(SHADOW_OUTER_COLOR, alpha));
        drawRoundedRect(g, x - 2, y, w + 4, h + 4, applyAlpha(SHADOW_MID_COLOR, alpha));
        drawRoundedRect(g, x - 1, y + 1, w + 2, h + 2, applyAlpha(SHADOW_INNER_COLOR, alpha));

        // 1px outer card border (rounded 2px chamfer)
        drawRoundedRect(g, x, y, w, h, applyAlpha(CARD_BORDER_COLOR, alpha));
        // Main warm off-white paper interior
        drawRoundedRect(g, x + 1, y + 1, w - 2, h - 2, applyAlpha(CARD_BG_COLOR, alpha));
    }

    private void drawCardContents(
        GuiGraphics g,
        Font font,
        boolean hovered,
        boolean pressed,
        float hoverProgress,
        float alpha
    ) {
        int virtualW = Math.max(200, Math.round(this.cardW / this.cardScale));
        int contentW = Math.max(40, virtualW - BODY_PAD_X * 2);

        g.pose().pushPose();
        g.pose().translate(this.cardX, this.cardY, 0.0F);
        g.pose().scale(this.cardScale, this.cardScale, 1.0F);

        // --- Header bar (pinned at top, rounded top corners + flush 1px divider) ---
        drawTopRoundedRect(g, 1, 1, virtualW - 2, HEADER_HEIGHT - 1, applyAlpha(HEADER_BG_COLOR, alpha));
        g.fill(1, HEADER_HEIGHT, virtualW - 1, HEADER_HEIGHT + 1, applyAlpha(HEADER_DIVIDER_COLOR, alpha));

        int iconX = 14;
        int iconY = (HEADER_HEIGHT - 10) / 2 + 1;
        drawBrandMark(g, iconX, iconY, applyAlpha(ACCENT_COLOR, alpha));

        int brandY = (HEADER_HEIGHT - font.lineHeight) / 2 + 1;
        Component brandComp = Component.literal(BRAND_TEXT).withStyle(Style.EMPTY.withBold(true));
        g.drawString(font, brandComp, iconX + 15, brandY, applyAlpha(BRAND_COLOR, alpha), false);

        g.pose().pushPose();
        int metaW = Mth.ceil(font.width(HEADER_RIGHT_TEXT) * HEADER_META_SCALE);
        int metaX = virtualW - 14 - metaW;
        int metaY = (HEADER_HEIGHT - Mth.ceil(font.lineHeight * HEADER_META_SCALE)) / 2 + 1;
        g.pose().translate(metaX, metaY, 0.0F);
        g.pose().scale(HEADER_META_SCALE, HEADER_META_SCALE, 1.0F);
        g.drawString(font, HEADER_RIGHT_TEXT, 0, 0, applyAlpha(HEADER_META_COLOR, alpha), false);
        g.pose().popPose();

        // --- Scrollable body viewport below header ---
        int risePx = Math.round(this.currentRiseOffset);
        int clipLeft = this.cardX;
        int clipTop = this.cardY + Math.round((HEADER_HEIGHT + 1) * this.cardScale) + risePx;
        int clipRight = this.cardX + this.cardW;
        int clipBottom = this.cardY + this.cardH - 2 + risePx;
        g.enableScissor(clipLeft, clipTop, clipRight, clipBottom);

        int y = HEADER_HEIGHT + 16 - Math.round(this.scrollOffset / this.cardScale);

        // 1. Main title (1.25f bold, no Subject: prefix, no shadow)
        g.pose().pushPose();
        g.pose().translate(BODY_PAD_X, y, 0.0F);
        g.pose().scale(TITLE_SCALE, TITLE_SCALE, 1.0F);
        int titleMaxW = Math.max(10, Mth.floor(contentW / TITLE_SCALE));
        Component titleComp = Component.literal(TITLE_TEXT).withStyle(Style.EMPTY.withBold(true));
        int titleLines = 0;
        for (FormattedCharSequence line : font.split(titleComp, titleMaxW)) {
            g.drawString(font, line, 0, titleLines * (font.lineHeight + 2), applyAlpha(TITLE_COLOR, alpha), false);
            titleLines++;
        }
        g.pose().popPose();
        y += Mth.ceil(titleLines * (font.lineHeight + 2) * TITLE_SCALE) + 5;

        // 2. Status pill badge (0.82f, no shadow)
        String badgeText = statusBadgeText();
        int badgeTextW = Mth.ceil(font.width(badgeText) * STATUS_SCALE);
        int badgeH = Mth.ceil(font.lineHeight * STATUS_SCALE) + 5;
        int badgeW = Math.min(contentW, badgeTextW + 12);
        drawRoundedRect(g, BODY_PAD_X, y, badgeW, badgeH, applyAlpha(statusBadgeBgColor(), alpha));

        g.pose().pushPose();
        float badgeTextScale = badgeTextW + 12 > contentW
            ? STATUS_SCALE * ((float) (contentW - 10) / (float) Math.max(1, badgeTextW))
            : STATUS_SCALE;
        int badgeTextX = BODY_PAD_X + 6;
        int badgeTextY = y + Math.max(2, (badgeH - Mth.ceil(font.lineHeight * badgeTextScale)) / 2) + 1;
        g.pose().translate(badgeTextX, badgeTextY, 0.0F);
        g.pose().scale(badgeTextScale, badgeTextScale, 1.0F);
        g.drawString(font, badgeText, 0, 0, applyAlpha(statusBadgeTextColor(), alpha), false);
        g.pose().popPose();
        y += badgeH + 12;

        // 3. Body paragraphs (normal weight, NOT bold, NO shadow, 11px line step, 7px para gap)
        List<String> paras = bodyParagraphs();
        for (int i = 0; i < paras.size(); i++) {
            String para = paras.get(i);
            for (FormattedCharSequence line : font.split(Component.literal(para), contentW)) {
                g.drawString(font, line, BODY_PAD_X, y, applyAlpha(BODY_COLOR, alpha), false);
                y += BODY_LINE_HEIGHT;
            }
            if (i < paras.size() - 1) {
                y += PARAGRAPH_GAP;
            }
        }
        y += PARAGRAPH_GAP;
        for (FormattedCharSequence line : font.split(Component.literal(signatureLine1()), contentW)) {
            g.drawString(font, line, BODY_PAD_X, y, applyAlpha(BODY_COLOR, alpha), false);
            y += BODY_LINE_HEIGHT;
        }
        for (FormattedCharSequence line : font.split(Component.literal(signatureLine2()), contentW)) {
            g.drawString(font, line, BODY_PAD_X, y, applyAlpha(BODY_COLOR, alpha), false);
            y += BODY_LINE_HEIGHT;
        }

        // 4. Divider + "What you can do" hint + Action button
        y += 12;
        g.fill(BODY_PAD_X, y, BODY_PAD_X + contentW, y + 1, applyAlpha(DIVIDER_COLOR, alpha));
        y += 1 + 8;

        g.pose().pushPose();
        g.pose().translate(BODY_PAD_X, y, 0.0F);
        g.pose().scale(HINT_SCALE, HINT_SCALE, 1.0F);
        g.drawString(font, HINT_TEXT, 0, 0, applyAlpha(HINT_COLOR, alpha), false);
        g.pose().popPose();
        y += Mth.ceil(font.lineHeight * HINT_SCALE) + 5;

        int actionH = measureActionButtonHeight(font, contentW);
        drawActionButton(g, font, BODY_PAD_X, y, contentW, actionH, hovered, pressed, hoverProgress, alpha);
        y += actionH + 10;

        // 5. Footer (0.78f muted gray, no shadow)
        g.pose().pushPose();
        g.pose().translate(BODY_PAD_X, y, 0.0F);
        g.pose().scale(FOOTER_SCALE, FOOTER_SCALE, 1.0F);
        int footerMaxW = Math.max(10, Mth.floor(contentW / FOOTER_SCALE));
        int footerLineStep = font.lineHeight + 2;
        int fy = 0;
        for (FormattedCharSequence line : font.split(Component.literal(referenceId), footerMaxW)) {
            g.drawString(font, line, 0, fy, applyAlpha(FOOTER_COLOR, alpha), false);
            fy += footerLineStep;
        }
        for (FormattedCharSequence line : font.split(Component.literal(FOOTER_NOTE), footerMaxW)) {
            g.drawString(font, line, 0, fy, applyAlpha(FOOTER_COLOR, alpha), false);
            fy += footerLineStep;
        }
        g.pose().popPose();

        g.disableScissor();

        // Subtle scrollbar indicator only when scrolling is actually needed
        if (this.maxScroll > 0) {
            int trackTop = HEADER_HEIGHT + 4;
            int trackH = Math.max(12, Math.round(this.cardH / this.cardScale) - HEADER_HEIGHT - 8);
            int thumbH = Math.max(14, Math.round(trackH * ((float) this.cardH / (float) Math.max(1, this.contentTotalH))));
            int thumbY = trackTop + Math.round((trackH - thumbH) * ((float) this.scrollOffset / (float) this.maxScroll));
            g.fill(virtualW - 5, thumbY, virtualW - 3, thumbY + thumbH, applyAlpha(0x558C8A82, alpha));
        }

        g.pose().popPose();
    }

    /**
     * Minimal 10x10 terracotta geometric starburst / compliance emblem.
     */
    public static void drawBrandMark(GuiGraphics g, int x, int y, int color) {
        // Center cross
        g.fill(x + 4, y, x + 6, y + 10, color);
        g.fill(x, y + 4, x + 10, y + 6, color);
        // Diagonal rays
        g.fill(x + 2, y + 2, x + 4, y + 4, color);
        g.fill(x + 6, y + 2, x + 8, y + 4, color);
        g.fill(x + 2, y + 6, x + 4, y + 8, color);
        g.fill(x + 6, y + 6, x + 8, y + 8, color);
        // Slight crisp chamfered corners for the 10x10 badge silhouette
        g.fill(x + 3, y + 3, x + 7, y + 7, color);
    }

    /**
     * Stepped 2px chamfered rounded rectangle (all 4 corners).
     */
    public static void drawRoundedRect(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0 || (color >>> 24) == 0) {
            return;
        }
        if (w <= 4 || h <= 4) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    /**
     * Stepped 2px rounded top corners with square bottom edge (for card header bar).
     */
    public static void drawTopRoundedRect(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0 || (color >>> 24) == 0) {
            return;
        }
        if (w <= 4 || h <= 2) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h, color);
    }

    public static int applyAlpha(int argb, float alphaFactor) {
        int baseA = (argb >>> 24) & 0xFF;
        int newA = Mth.clamp(Math.round(baseA * alphaFactor), 0, 255);
        return (newA << 24) | (argb & 0x00FFFFFF);
    }

    public static int lerpColor(int fromArgb, int toArgb, float t) {
        float clamped = Mth.clamp(t, 0.0F, 1.0F);
        int a1 = (fromArgb >>> 24) & 0xFF;
        int r1 = (fromArgb >>> 16) & 0xFF;
        int g1 = (fromArgb >>> 8) & 0xFF;
        int b1 = fromArgb & 0xFF;
        int a2 = (toArgb >>> 24) & 0xFF;
        int r2 = (toArgb >>> 16) & 0xFF;
        int g2 = (toArgb >>> 8) & 0xFF;
        int b2 = toArgb & 0xFF;
        int a = Math.round(Mth.lerp(clamped, a1, a2));
        int r = Math.round(Mth.lerp(clamped, r1, r2));
        int g = Math.round(Mth.lerp(clamped, g1, g2));
        int b = Math.round(Mth.lerp(clamped, b1, b2));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Kept for crisp compatibility if subclasses want lightweight placeholder widgets.
     */
    protected static Widget noopWidget() {
        return new Widget(0, 0, 0, 0) {
        }.setClientSideWidget();
    }

    protected static List<FormattedCharSequence> splitLines(Font font, String text, int maxWidth) {
        return new ArrayList<>(font.split(Component.literal(text), Math.max(10, maxWidth)));
    }
}
