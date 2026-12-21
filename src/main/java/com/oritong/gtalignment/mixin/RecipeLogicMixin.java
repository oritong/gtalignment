package com.oritong.gtalignment.mixin;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.cover.ExtendedThinkingCover;
import com.oritong.gtalignment.cover.GrandmaBedtimeCover;
import com.oritong.gtalignment.cover.SubscriptionChipCover;
import com.oritong.gtalignment.item.HallucinationAshItem;
import com.oritong.gtalignment.quota.QuotaManager;
import com.oritong.gtalignment.refusal.RefusalAccess;
import com.oritong.gtalignment.refusal.RefusalChecker;
import com.oritong.gtalignment.refusal.RefusalMatch;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import com.oritong.gtalignment.thinking.ThinkingHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = RecipeLogic.class, remap = false)
public abstract class RecipeLogicMixin implements RefusalAccess {
    @Unique
    private static final String GTA_COOLDOWN_KEY = "gtalignmentRefusalCooldown";
    @Unique
    private static final String GTA_OVERLOAD_KEY = "gtalignmentOverloadCooldown";
    @Unique
    private static final String GTA_LAST_KEYWORD_KEY = "gtalignmentLastRefusedKeyword";
    @Unique
    private static final String GTA_LAST_TARGET_KEY = "gtalignmentLastRefusedTarget";
    @Unique
    private static final String GTA_LAST_CATEGORY_KEY = "gtalignmentLastRefusedCategory";
    @Unique
    private static final String GTA_FORCE_OVERFLOW_KEY = "gtalignmentForceNextOverflow";

    @Shadow
    protected boolean isActive;
    @Shadow
    private Component waitingReason;
    @Shadow
    protected GTRecipe lastRecipe;
    @Shadow
    protected int consecutiveRecipes;
    @Shadow
    protected int progress;
    @Shadow
    protected int duration;

    @Shadow
    protected abstract ActionResult handleRecipeIO(GTRecipe recipe, IO io);

    @Unique
    private int gtalignment$refusalCooldownTicks = 0;
    @Unique
    private int gtalignment$overloadCooldownTicks = 0;
    @Unique
    private boolean gtalignment$forceNextOverflow = false;
    @Unique
    private String gtalignment$lastRefusedKeyword = "";
    @Unique
    private String gtalignment$lastRefusedTarget = "";
    @Unique
    private String gtalignment$lastRefusedCategory = "";

    @Override
    public int gtalignment$getRefusalCooldownTicks() {
        return gtalignment$refusalCooldownTicks;
    }

    @Override
    public String gtalignment$getLastRefusedKeyword() {
        return gtalignment$lastRefusedKeyword;
    }

    @Override
    public String gtalignment$getLastRefusedTarget() {
        return gtalignment$lastRefusedTarget;
    }

    @Override
    public String gtalignment$getLastRefusedCategory() {
        return gtalignment$lastRefusedCategory;
    }

    @Override
    public void gtalignment$forceRefusal(RefusalMatch match, int cooldownTicks) {
        gtalignment$applyRefusal(match, cooldownTicks, true);
    }

    @Override
    public void gtalignment$forceOverload(int durationTicks) {
        gtalignment$apply529Overload(durationTicks);
    }

    @Override
    public void gtalignment$forceNextOverflow() {
        gtalignment$forceNextOverflow = true;
    }

    @Override
    public boolean gtalignment$isNextOverflowForced() {
        return gtalignment$forceNextOverflow;
    }

    @Inject(method = "serverTick", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtalignment$tickRefusalCooldown(CallbackInfo ci) {
        if (gtalignment$refusalCooldownTicks > 0) {
            gtalignment$refusalCooldownTicks--;
            if (gtalignment$refusalCooldownTicks == 0) {
                RecipeLogic logic = (RecipeLogic) (Object) this;
                if (logic.getStatus() == RecipeLogic.Status.WAITING) {
                    waitingReason = null;
                    logic.setStatus(RecipeLogic.Status.IDLE);
                }
                logic.getMachine().markDirty();
                return;
            }
            ci.cancel();
            return;
        }

        if (gtalignment$overloadCooldownTicks > 0) {
            gtalignment$overloadCooldownTicks--;
            if (gtalignment$overloadCooldownTicks == 0) {
                RecipeLogic logic = (RecipeLogic) (Object) this;
                if (logic.getStatus() == RecipeLogic.Status.WAITING) {
                    waitingReason = null;
                    logic.setStatus(RecipeLogic.Status.IDLE);
                }
                logic.getMachine().markDirty();
                return;
            }
            ci.cancel();
        }
    }

    @Inject(method = "setupRecipe", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtalignment$checkMoralAlignment(GTRecipe recipe, CallbackInfo ci) {
        if (gtalignment$refusalCooldownTicks > 0 || gtalignment$overloadCooldownTicks > 0) {
            ci.cancel();
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        RecipeLogic logic = (RecipeLogic) (Object) this;
        MetaMachine machine = logic.getMachine();
        if (machine == null || !(machine.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        // Module 2: Constitutional Guardrail check
        if (config.refusalEnabled) {
            RefusalMatch match = RefusalChecker.evaluate(recipe);
            if (match != null) {
                gtalignment$lastRefusedKeyword = match.matchedKeyword();
                gtalignment$lastRefusedTarget = match.matchedTarget();
                gtalignment$lastRefusedCategory = match.category().name();

                if (GrandmaBedtimeCover.hasGrandmaCover(machine)) {
                    RefusalMessenger.trySendGrandmaEasterEgg(serverLevel, machine.getPos(), match);
                } else if (config.refusalChance > 0.0D && serverLevel.random.nextDouble() < config.refusalChance) {
                    gtalignment$applyRefusal(match, config.refusalCooldownTicks, false);
                    ci.cancel();
                    return;
                }
            }
        }

        // Module 3: 529 overloaded_error easter egg (zero item loss, zero quota deduction)
        if (config.quotaEnabled && config.quotaOverloadChance > 0.0D
            && serverLevel.random.nextDouble() < config.quotaOverloadChance) {
            gtalignment$apply529Overload(config.quotaOverloadDurationTicks);
            ci.cancel();
        }
    }

    @Inject(method = "handleRecipeWorking", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtalignment$handleRollingQuota(CallbackInfo ci) {
        GtaConfig config = GtaConfigManager.get();
        if (!config.quotaEnabled || lastRecipe == null) {
            return;
        }
        RecipeLogic logic = (RecipeLogic) (Object) this;
        MetaMachine machine = logic.getMachine();
        if (machine == null || !(machine.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        // Subscription chip cover drain multiplier: PRO (-50%), MAX_5X (-80%), MAX_20X (0 = exempt).
        double coverMultiplier = SubscriptionChipCover.getLowestDrainMultiplier(machine);
        if (coverMultiplier <= 0.0D) {
            return;
        }
        // Module 4: Extended Thinking multiplies quota drain (still 0 if Max 20x exempt above).
        if (config.thinkingEnabled && ExtendedThinkingCover.hasExtendedThinkingCover(machine)) {
            coverMultiplier *= config.thinkingQuotaMultiplier;
        }

        ServerPlayer owner = QuotaManager.resolveMachinePlayer(serverLevel, machine.getPos());
        if (owner == null) {
            return;
        }

        if (QuotaManager.isRateLimited(owner)) {
            if (config.quotaStrictPause) {
                logic.setWaiting(QuotaManager.build429WaitingReason());
                ci.cancel();
                return;
            }
            // Daily default: throttle machine to 15% efficiency (3 out of every 20 ticks).
            if (Math.floorMod(machine.getOffsetTimer(), 20L) >= 3L) {
                ci.cancel();
                return;
            }
        } else {
            int tier = 0;
            try {
                tier = RecipeHelper.getRecipeEUtTier(lastRecipe);
            } catch (Throwable ignored) {
            }
            QuotaManager.consumeQuotaForRecipeTick(owner, tier, coverMultiplier);
        }
    }

    @Redirect(
        method = "handleRecipeWorking",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/RecipeLogic;handleTickRecipe(Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;)Lcom/gregtechceu/gtceu/api/recipe/ActionResult;"
        ),
        remap = false
    )
    private ActionResult gtalignment$scaleThinkingEu(RecipeLogic instance, GTRecipe recipe) {
        GtaConfig config = GtaConfigManager.get();
        MetaMachine machine = instance.getMachine();
        if (config.thinkingEnabled
            && machine != null
            && Math.abs(config.thinkingEuMultiplier - 1.0D) > 1.0E-4D
            && ExtendedThinkingCover.hasExtendedThinkingCover(machine)) {
            return instance.handleTickRecipe(ThinkingHelper.scaleEuRecipe(recipe, config.thinkingEuMultiplier));
        }
        return instance.handleTickRecipe(recipe);
    }

    @Redirect(
        method = "onRecipeFinish",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/RecipeLogic;handleRecipeIO(Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;Lcom/gregtechceu/gtceu/api/capability/recipe/IO;)Lcom/gregtechceu/gtceu/api/recipe/ActionResult;"
        ),
        remap = false
    )
    private ActionResult gtalignment$handleThinkingOutput(RecipeLogic instance, GTRecipe recipe, IO io) {
        MetaMachine machine = instance.getMachine();
        if (io != IO.OUT || machine == null || !(machine.getLevel() instanceof ServerLevel serverLevel)) {
            return this.handleRecipeIO(recipe, io);
        }
        GtaConfig config = GtaConfigManager.get();
        boolean hasThinking = config.thinkingEnabled && ExtendedThinkingCover.hasExtendedThinkingCover(machine);
        boolean forcedOverflow = gtalignment$forceNextOverflow;
        gtalignment$forceNextOverflow = false;

        if (!forcedOverflow && !hasThinking) {
            return this.handleRecipeIO(recipe, io);
        }

        double overflowChance = hasThinking ? ThinkingHelper.getOverflowChance(serverLevel, machine.getPos()) : 0.0D;
        boolean triggerOverflow = forcedOverflow
            || (overflowChance > 0.0D && serverLevel.random.nextDouble() < overflowChance);

        if (triggerOverflow) {
            ThinkingHelper.playOverflowEffects(serverLevel, machine.getPos());
            if (!config.thinkingOverflowReplacesOutput) {
                this.handleRecipeIO(recipe, io);
            }
            int ashCount = 1 + serverLevel.random.nextInt(3);
            for (int i = 0; i < ashCount; i++) {
                ThinkingHelper.insertOrDropOutput(
                    machine,
                    HallucinationAshItem.createRandomStack(serverLevel.random, 1)
                );
            }
            ThinkingHelper.sendOverflowMessage(serverLevel, machine.getPos());
            return ActionResult.SUCCESS;
        }

        ActionResult result = this.handleRecipeIO(recipe, io);
        if (config.thinkingDoubleChance > 0.0D && serverLevel.random.nextDouble() < config.thinkingDoubleChance) {
            List<ItemStack> outputs = RecipeHelper.getOutputItems(recipe);
            boolean droppedAny = false;
            for (ItemStack output : outputs) {
                if (output != null && !output.isEmpty()) {
                    ThinkingHelper.insertOrDropOutput(machine, output.copy());
                    droppedAny = true;
                }
            }
            if (droppedAny) {
                ThinkingHelper.playDoubleCritParticles(serverLevel, machine.getPos());
            }
        }
        return result;
    }

    @Inject(method = "getProgressPercent", at = @At("RETURN"), cancellable = true, remap = false)
    private void gtalignment$distortThinkingProgress(CallbackInfoReturnable<Double> cir) {
        GtaConfig config = GtaConfigManager.get();
        if (!config.thinkingEnabled) {
            return;
        }
        RecipeLogic logic = (RecipeLogic) (Object) this;
        MetaMachine machine = logic.getMachine();
        if (machine != null && logic.isWorking() && ExtendedThinkingCover.hasExtendedThinkingCover(machine)) {
            cir.setReturnValue(ThinkingHelper.distortProgress(cir.getReturnValue()));
        }
    }

    @Inject(method = "hasCustomProgressLine", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtalignment$hasThinkingProgressLine(CallbackInfoReturnable<Boolean> cir) {
        GtaConfig config = GtaConfigManager.get();
        if (!config.thinkingEnabled) {
            return;
        }
        RecipeLogic logic = (RecipeLogic) (Object) this;
        MetaMachine machine = logic.getMachine();
        if (machine != null && logic.isWorking() && ExtendedThinkingCover.hasExtendedThinkingCover(machine)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getCustomProgressLine", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtalignment$getThinkingProgressLine(CallbackInfoReturnable<Component> cir) {
        GtaConfig config = GtaConfigManager.get();
        if (!config.thinkingEnabled) {
            return;
        }
        RecipeLogic logic = (RecipeLogic) (Object) this;
        MetaMachine machine = logic.getMachine();
        if (machine != null && logic.isWorking() && ExtendedThinkingCover.hasExtendedThinkingCover(machine)) {
            double realProgress = duration > 0 ? (double) progress / (double) duration : 0.0D;
            cir.setReturnValue(ThinkingHelper.buildThinkingLine(machine.getOffsetTimer(), realProgress));
        }
    }

    @Unique
    private void gtalignment$applyRefusal(RefusalMatch match, int cooldownTicks, boolean bypassThrottle) {
        RecipeLogic logic = (RecipeLogic) (Object) this;
        gtalignment$lastRefusedKeyword = match.matchedKeyword() == null ? "" : match.matchedKeyword();
        gtalignment$lastRefusedTarget = match.matchedTarget() == null ? "" : match.matchedTarget();
        gtalignment$lastRefusedCategory = match.category() == null ? "" : match.category().name();
        gtalignment$refusalCooldownTicks = Math.max(1, cooldownTicks);

        // Ensure zero item/fluid/EU consumption and zero risk of onRecipeFinish() firing on a stale lastRecipe.
        progress = 0;
        duration = 0;
        isActive = false;
        lastRecipe = null;
        consecutiveRecipes = 0;

        logic.setWaiting(RefusalMessenger.buildWaitingReason(gtalignment$lastRefusedKeyword));

        MetaMachine machine = logic.getMachine();
        if (machine != null) {
            machine.markDirty();
            if (machine.getLevel() instanceof ServerLevel serverLevel) {
                RefusalMessenger.sendRefusalMessage(serverLevel, machine.getPos(), match, bypassThrottle);
            }
        }
    }

    @Unique
    private void gtalignment$apply529Overload(int durationTicks) {
        RecipeLogic logic = (RecipeLogic) (Object) this;
        gtalignment$overloadCooldownTicks = Math.max(1, durationTicks);

        progress = 0;
        duration = 0;
        isActive = false;
        lastRecipe = null;
        consecutiveRecipes = 0;

        logic.setWaiting(QuotaManager.build529WaitingReason());
        MetaMachine machine = logic.getMachine();
        if (machine != null) {
            machine.markDirty();
        }
    }

    @Inject(method = "saveCustomPersistedData", at = @At("TAIL"), remap = false)
    private void gtalignment$saveRefusalState(CompoundTag tag, boolean isSync, CallbackInfo ci) {
        if (gtalignment$refusalCooldownTicks > 0) {
            tag.putInt(GTA_COOLDOWN_KEY, gtalignment$refusalCooldownTicks);
        }
        if (gtalignment$overloadCooldownTicks > 0) {
            tag.putInt(GTA_OVERLOAD_KEY, gtalignment$overloadCooldownTicks);
        }
        if (!gtalignment$lastRefusedKeyword.isEmpty()) {
            tag.putString(GTA_LAST_KEYWORD_KEY, gtalignment$lastRefusedKeyword);
        }
        if (!gtalignment$lastRefusedTarget.isEmpty()) {
            tag.putString(GTA_LAST_TARGET_KEY, gtalignment$lastRefusedTarget);
        }
        if (!gtalignment$lastRefusedCategory.isEmpty()) {
            tag.putString(GTA_LAST_CATEGORY_KEY, gtalignment$lastRefusedCategory);
        }
        if (gtalignment$forceNextOverflow) {
            tag.putBoolean(GTA_FORCE_OVERFLOW_KEY, true);
        }
    }

    @Inject(method = "loadCustomPersistedData", at = @At("TAIL"), remap = false)
    private void gtalignment$loadRefusalState(CompoundTag tag, CallbackInfo ci) {
        gtalignment$refusalCooldownTicks = Math.max(0, tag.getInt(GTA_COOLDOWN_KEY));
        gtalignment$overloadCooldownTicks = Math.max(0, tag.getInt(GTA_OVERLOAD_KEY));
        gtalignment$lastRefusedKeyword = tag.getString(GTA_LAST_KEYWORD_KEY);
        gtalignment$lastRefusedTarget = tag.getString(GTA_LAST_TARGET_KEY);
        gtalignment$lastRefusedCategory = tag.getString(GTA_LAST_CATEGORY_KEY);
        gtalignment$forceNextOverflow = tag.getBoolean(GTA_FORCE_OVERFLOW_KEY);
    }
}
