package com.oritong.gtalignment.client;

import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.client.ui.QuotaHudOverlay;
import com.oritong.gtalignment.client.ui.SenateCrosshairOverlay;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GtAlignmentMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GtaClientModEvents {
    private GtaClientModEvents() {
    }

    @SubscribeEvent
    public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(
            VanillaGuiOverlay.HOTBAR.id(),
            "quota_hud",
            QuotaHudOverlay.OVERLAY
        );
        event.registerBelow(
            VanillaGuiOverlay.CROSSHAIR.id(),
            "senate_crosshair_status",
            SenateCrosshairOverlay.OVERLAY
        );
    }
}
