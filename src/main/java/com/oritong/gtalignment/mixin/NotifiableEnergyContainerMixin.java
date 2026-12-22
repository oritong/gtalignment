package com.oritong.gtalignment.mixin;

import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableEnergyContainer;
import com.oritong.gtalignment.degrade.DegradeManager;
import com.oritong.gtalignment.senate.EnergyContainerAccess;
import com.oritong.gtalignment.senate.SenateSecurityManager;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = NotifiableEnergyContainer.class, remap = false)
public abstract class NotifiableEnergyContainerMixin implements EnergyContainerAccess {
    @Shadow
    private long inputAmperage;

    @Shadow
    private long outputAmperage;

    @Unique
    private long gtalignment$activeInputVoltage = 0L;
    @Unique
    private long gtalignment$degradeInputTick = Long.MIN_VALUE;
    @Unique
    private long gtalignment$degradeInputEnergyGiven = 0L;
    @Unique
    private long gtalignment$degradeOutputRealAmps = 0L;

    @Override
    public long gtalignment$getRawInputAmperage() {
        return inputAmperage;
    }

    @Override
    public long gtalignment$getRawOutputAmperage() {
        return outputAmperage;
    }

    @Inject(method = "getInputAmperage", at = @At("RETURN"), cancellable = true, remap = false)
    private void gtalignment$throttleInputAmps(CallbackInfoReturnable<Long> cir) {
        long raw = cir.getReturnValue();
        MetaMachine machine = ((NotifiableEnergyContainer) (Object) this).getMachine();
        long allowed = SenateSecurityManager.getAllowedAmperage(machine, raw);
        if (allowed != raw) {
            cir.setReturnValue(allowed);
        }
    }

    @Inject(method = "getOutputAmperage", at = @At("RETURN"), cancellable = true, remap = false)
    private void gtalignment$throttleOutputAmps(CallbackInfoReturnable<Long> cir) {
        long raw = cir.getReturnValue();
        MetaMachine machine = ((NotifiableEnergyContainer) (Object) this).getMachine();
        long allowed = SenateSecurityManager.getAllowedAmperage(machine, raw);
        if (allowed != raw) {
            cir.setReturnValue(allowed);
        }
    }

    // Module 6 input side: bill full accepted amps to the grid, but only credit up to 1A/tick internally.
    @Inject(method = "acceptEnergyFromNetwork", at = @At("HEAD"), remap = false)
    private void gtalignment$captureInputVoltage(
        Direction side,
        long voltage,
        long amperage,
        CallbackInfoReturnable<Long> cir
    ) {
        gtalignment$activeInputVoltage = Math.max(0L, voltage);
        MetaMachine machine = ((NotifiableEnergyContainer) (Object) this).getMachine();
        if (machine != null) {
            long tick = machine.getOffsetTimer();
            if (tick != gtalignment$degradeInputTick) {
                gtalignment$degradeInputTick = tick;
                gtalignment$degradeInputEnergyGiven = 0L;
            }
        }
    }

    @Redirect(
        method = "acceptEnergyFromNetwork",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/NotifiableEnergyContainer;setEnergyStored(J)V"
        ),
        remap = false
    )
    private void gtalignment$quantizeInputEnergy(NotifiableEnergyContainer instance, long newEnergy) {
        MetaMachine machine = instance.getMachine();
        long current = instance.getEnergyStored();
        if (newEnergy > current && DegradeManager.isDegraded(machine)) {
            long maxAllowedAdd = Math.max(0L, gtalignment$activeInputVoltage - gtalignment$degradeInputEnergyGiven);
            long actualAdd = Math.min(newEnergy - current, maxAllowedAdd);
            gtalignment$degradeInputEnergyGiven += actualAdd;
            instance.setEnergyStored(current + actualAdd);
            return;
        }
        instance.setEnergyStored(newEnergy);
    }

    // Module 6 output side (standard energy/dynamo/substation hatches): deliver <= 1A, bill full allowed amps.
    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private void gtalignment$resetOutputTick(CallbackInfo ci) {
        gtalignment$degradeOutputRealAmps = 0L;
    }

    @Redirect(
        method = "serverTick",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/capability/IEnergyContainer;acceptEnergyFromNetwork(Lnet/minecraft/core/Direction;JJ)J"
        ),
        remap = false
    )
    private long gtalignment$quantizeOutputAmps(IEnergyContainer target, Direction side, long voltage, long amperage) {
        MetaMachine machine = ((NotifiableEnergyContainer) (Object) this).getMachine();
        if (!DegradeManager.isDegraded(machine)) {
            return target.acceptEnergyFromNetwork(side, voltage, amperage);
        }
        long realCap = Math.max(0L, 1L - gtalignment$degradeOutputRealAmps);
        if (realCap <= 0L) {
            return 0L;
        }
        long realDelivered = target.acceptEnergyFromNetwork(side, voltage, Math.min(amperage, realCap));
        if (realDelivered > 0L) {
            gtalignment$degradeOutputRealAmps += realDelivered;
            // Report full billed amperage back to serverTick so own buffer is deducted accordingly.
            return amperage;
        }
        return 0L;
    }
}
