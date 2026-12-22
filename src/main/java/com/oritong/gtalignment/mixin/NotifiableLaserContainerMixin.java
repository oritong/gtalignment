package com.oritong.gtalignment.mixin;

import com.gregtechceu.gtceu.api.capability.ILaserContainer;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableLaserContainer;
import com.oritong.gtalignment.degrade.DegradeManager;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NotifiableLaserContainer.class, remap = false)
public abstract class NotifiableLaserContainerMixin {
    @Unique
    private long gtalignment$degradeLaserOutputRealAmps = 0L;

    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private void gtalignment$resetLaserOutputTick(CallbackInfo ci) {
        gtalignment$degradeLaserOutputRealAmps = 0L;
    }

    @Redirect(
        method = "serverTick",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/capability/ILaserContainer;acceptEnergyFromNetwork(Lnet/minecraft/core/Direction;JJ)J"
        ),
        remap = false
    )
    private long gtalignment$quantizeLaserOutputAmps(ILaserContainer target, Direction side, long voltage, long amperage) {
        MetaMachine machine = ((NotifiableLaserContainer) (Object) this).getMachine();
        if (!DegradeManager.isDegraded(machine)) {
            return target.acceptEnergyFromNetwork(side, voltage, amperage);
        }
        long realCap = Math.max(0L, 1L - gtalignment$degradeLaserOutputRealAmps);
        if (realCap <= 0L) {
            return 0L;
        }
        long realDelivered = target.acceptEnergyFromNetwork(side, voltage, Math.min(amperage, realCap));
        if (realDelivered > 0L) {
            gtalignment$degradeLaserOutputRealAmps += realDelivered;
            return amperage;
        }
        return 0L;
    }
}
