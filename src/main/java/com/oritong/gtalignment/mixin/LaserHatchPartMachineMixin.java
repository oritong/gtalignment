package com.oritong.gtalignment.mixin;

import com.gregtechceu.gtceu.common.item.PortableScannerBehavior;
import com.gregtechceu.gtceu.common.machine.multiblock.part.LaserHatchPartMachine;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.degrade.DegradeManager;
import com.oritong.gtalignment.senate.SenateSecurityManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = LaserHatchPartMachine.class, remap = false)
public abstract class LaserHatchPartMachineMixin {
    @Inject(method = "getDataInfo", at = @At("RETURN"), remap = false)
    private void gtalignment$appendSenateDataInfo(
        PortableScannerBehavior.DisplayMode mode,
        CallbackInfoReturnable<List<Component>> cir
    ) {
        LaserHatchPartMachine self = (LaserHatchPartMachine) (Object) this;
        List<Component> lines = cir.getReturnValue();
        if (lines == null) {
            return;
        }
        int rated = SenateSecurityManager.getRatedAmperage(self);
        if (SenateSecurityManager.requiresApproval(self)) {
            GtaConfig config = GtaConfigManager.get();
            if (SenateSecurityManager.isApproved(self.getLevel(), self.getPos())) {
                String permit = SenateSecurityManager.getPermitId(self.getLevel(), self.getPos());
                lines.add(Component.translatable("tooltip.gtalignment.senate_approved", rated, permit)
                    .withStyle(ChatFormatting.GREEN));
            } else {
                int allowed = config.ampStrictBlock ? 0 : Math.min(rated, config.ampSecurityThreshold);
                int restricted = Math.max(0, rated - allowed);
                lines.add(Component.translatable("tooltip.gtalignment.senate_hold", allowed, rated, restricted)
                    .withStyle(ChatFormatting.RED));
            }
        }
        if (DegradeManager.isExposedDegraded(self.getLevel(), self.getPos())) {
            lines.add(Component.translatable("tooltip.gtalignment.degrade_exposed", rated)
                .withStyle(ChatFormatting.RED));
        }
    }
}
