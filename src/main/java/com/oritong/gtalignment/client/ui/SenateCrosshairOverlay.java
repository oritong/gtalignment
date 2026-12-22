package com.oritong.gtalignment.client.ui;

import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.senate.HatchStatusHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.List;

public final class SenateCrosshairOverlay {
    private static final int BG_HOLD = 0xD8FCECE8;
    private static final int BORDER_HOLD = 0xFFCC7866;
    private static final int TEXT_HOLD = 0xFF8F2917;
    private static final int BG_OK = 0xD8E7F5EC;
    private static final int BORDER_OK = 0xFF4F9A6B;
    private static final int TEXT_OK = 0xFF1E5634;

    public static final IGuiOverlay OVERLAY = SenateCrosshairOverlay::render;

    private SenateCrosshairOverlay() {
    }

    private static void render(ForgeGui gui, GuiGraphics g, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null || mc.options.hideGui) {
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        if (!HatchStatusHelper.shouldShowInCrosshair(config)) {
            return;
        }
        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        List<HatchStatusHelper.StatusLine> lines = HatchStatusHelper.buildStatusLines(mc.level, blockHit.getBlockPos());
        if (lines.isEmpty()) {
            return;
        }

        Font font = mc.font;
        float scale = 0.78F;
        int y = screenHeight / 2 + 16;
        for (HatchStatusHelper.StatusLine line : lines) {
            String text = line.component().getString();
            int bg = line.positive() ? BG_OK : BG_HOLD;
            int border = line.positive() ? BORDER_OK : BORDER_HOLD;
            int fg = line.positive() ? TEXT_OK : TEXT_HOLD;

            int textW = Mth.ceil(font.width(text) * scale);
            int pillW = textW + 12;
            int pillH = 14;
            int x = (screenWidth - pillW) / 2;

            SafeguardsPopupScreen.drawRoundedRect(g, x, y, pillW, pillH, border);
            SafeguardsPopupScreen.drawRoundedRect(g, x + 1, y + 1, pillW - 2, pillH - 2, bg);
            g.pose().pushPose();
            g.pose().translate(x + 6, y + 3.5F, 0.0F);
            g.pose().scale(scale, scale, 1.0F);
            g.drawString(font, text, 0, 0, fg, false);
            g.pose().popPose();
            y += pillH + 3;
        }
    }
}
