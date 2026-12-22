package com.oritong.gtalignment.compat.jade;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.degrade.DegradeManager;
import com.oritong.gtalignment.degrade.DegradeRecord;
import com.oritong.gtalignment.senate.HatchStatusHelper;
import com.oritong.gtalignment.senate.SenateSecurityManager;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public final class GtaJadeHatchProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    public static final GtaJadeHatchProvider INSTANCE = new GtaJadeHatchProvider();
    public static final ResourceLocation UID = new ResourceLocation(GtAlignmentMod.MOD_ID, "hatch_status");

    private static final String KEY_RATED = "gtaRatedAmps";
    private static final String KEY_REQUIRES_SENATE = "gtaRequiresSenate";
    private static final String KEY_APPROVED = "gtaApproved";
    private static final String KEY_PERMIT = "gtaPermitId";
    private static final String KEY_EXPOSED_DEGRADE = "gtaExposedDegrade";

    private GtaJadeHatchProvider() {
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        MetaMachine machine = MetaMachine.getMachine(serverLevel, accessor.getPosition());
        if (!SenateSecurityManager.isControlledHatch(machine)) {
            return;
        }
        int rated = SenateSecurityManager.getRatedAmperage(machine);
        boolean requiresSenate = SenateSecurityManager.requiresApproval(machine);
        boolean approved = requiresSenate && SenateSecurityManager.isApproved(serverLevel, accessor.getPosition());
        DegradeRecord degrade = DegradeManager.getRecord(serverLevel, accessor.getPosition());
        boolean exposedDegrade = degrade.degraded() && degrade.exposed();

        if (!requiresSenate && !exposedDegrade) {
            return;
        }
        data.putInt(KEY_RATED, rated);
        data.putBoolean(KEY_REQUIRES_SENATE, requiresSenate);
        if (requiresSenate) {
            data.putBoolean(KEY_APPROVED, approved);
            if (approved) {
                data.putString(KEY_PERMIT, SenateSecurityManager.getPermitId(serverLevel, accessor.getPosition()));
            }
        }
        if (exposedDegrade) {
            data.putBoolean(KEY_EXPOSED_DEGRADE, true);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig pluginConfig) {
        GtaConfig config = GtaConfigManager.get();
        if (!HatchStatusHelper.shouldShowInTooltipMod(config)) {
            return;
        }

        CompoundTag serverData = accessor.getServerData();
        if (serverData != null && serverData.contains(KEY_RATED)) {
            int rated = serverData.getInt(KEY_RATED);
            if (serverData.getBoolean(KEY_REQUIRES_SENATE)) {
                if (serverData.getBoolean(KEY_APPROVED)) {
                    tooltip.add(Component.translatable("tooltip.gtalignment.senate_approved", rated, serverData.getString(KEY_PERMIT))
                        .withStyle(ChatFormatting.GREEN));
                } else {
                    int allowed = config.ampStrictBlock ? 0 : Math.min(rated, config.ampSecurityThreshold);
                    int restricted = Math.max(0, rated - allowed);
                    tooltip.add(Component.translatable("tooltip.gtalignment.senate_hold", allowed, rated, restricted)
                        .withStyle(ChatFormatting.RED));
                }
            }
            if (serverData.getBoolean(KEY_EXPOSED_DEGRADE)) {
                tooltip.add(Component.translatable("tooltip.gtalignment.degrade_exposed", rated)
                    .withStyle(ChatFormatting.RED));
            }
            return;
        }

        // Fallback to client-synced cache if server data hasn't arrived yet (e.g. server without Jade plugin)
        for (HatchStatusHelper.StatusLine line : HatchStatusHelper.buildStatusLines(accessor.getLevel(), accessor.getPosition())) {
            tooltip.add(line.component());
        }
    }
}
