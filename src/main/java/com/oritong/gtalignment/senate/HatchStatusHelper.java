package com.oritong.gtalignment.senate;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.oritong.chocomocha_core.api.platform.ChocoPlatform;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.degrade.DegradeManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared hatch status line builder & display routing between Crosshair pill and Jade / TOP.
 */
public final class HatchStatusHelper {
    public record StatusLine(Component component, boolean positive) {
    }

    private HatchStatusHelper() {
    }

    public static boolean isTooltipModLoaded() {
        return ChocoPlatform.services().isModLoaded("jade")
            || ChocoPlatform.services().isModLoaded("theoneprobe");
    }

    public static boolean shouldShowInCrosshair(GtaConfig config) {
        return switch (config.hatchStatusDisplayMode) {
            case "CROSSHAIR", "BOTH" -> true;
            case "HUD_MOD" -> false;
            default -> !isTooltipModLoaded(); // AUTO
        };
    }

    public static boolean shouldShowInTooltipMod(GtaConfig config) {
        return switch (config.hatchStatusDisplayMode) {
            case "HUD_MOD", "BOTH" -> true;
            case "CROSSHAIR" -> false;
            default -> isTooltipModLoaded(); // AUTO
        };
    }

    public static List<StatusLine> buildStatusLines(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return List.of();
        }
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!SenateSecurityManager.isControlledHatch(machine)) {
            return List.of();
        }
        GtaConfig config = GtaConfigManager.get();
        int rated = SenateSecurityManager.getRatedAmperage(machine);
        List<StatusLine> lines = new ArrayList<>(2);

        if (SenateSecurityManager.requiresApproval(machine)) {
            if (SenateSecurityManager.isApproved(level, pos)) {
                String permit = SenateSecurityManager.getPermitId(level, pos);
                lines.add(new StatusLine(
                    Component.translatable("tooltip.gtalignment.senate_approved", rated, permit)
                        .withStyle(ChatFormatting.GREEN),
                    true
                ));
            } else {
                int allowed = config.ampStrictBlock ? 0 : Math.min(rated, config.ampSecurityThreshold);
                int restricted = Math.max(0, rated - allowed);
                lines.add(new StatusLine(
                    Component.translatable("tooltip.gtalignment.senate_hold", allowed, rated, restricted)
                        .withStyle(ChatFormatting.RED),
                    false
                ));
            }
        }

        // Only shown once exposed by Fingerprint Probe; unexposed degraded hatches stay strictly silent.
        if (DegradeManager.isExposedDegraded(level, pos)) {
            lines.add(new StatusLine(
                Component.translatable("tooltip.gtalignment.degrade_exposed", rated)
                    .withStyle(ChatFormatting.RED),
                false
            ));
        }

        return lines;
    }
}
