package com.oritong.gtalignment.command;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.cover.ExtendedThinkingCover;
import com.oritong.gtalignment.cover.GrandmaBedtimeCover;
import com.oritong.gtalignment.degrade.DegradeManager;
import com.oritong.gtalignment.degrade.DegradeRecord;
import com.oritong.gtalignment.item.HallucinationAshItem;
import com.oritong.gtalignment.network.OpenCancelModalPacket;
import com.oritong.gtalignment.network.OpenSenateHearingPacket;
import com.oritong.gtalignment.network.ShowPopupPacket;
import com.oritong.gtalignment.quota.PlayerQuotaData;
import com.oritong.gtalignment.quota.QuotaManager;
import com.oritong.gtalignment.quota.SubscriptionTier;
import com.oritong.gtalignment.refusal.RefusalAccess;
import com.oritong.gtalignment.refusal.RefusalChecker;
import com.oritong.gtalignment.refusal.RefusalMatch;
import com.oritong.gtalignment.risk.PlayerRiskData;
import com.oritong.gtalignment.risk.RiskManager;
import com.oritong.gtalignment.senate.SenateSecurityManager;
import com.oritong.gtalignment.thinking.ThinkingHelper;
import com.oritong.gtalignment.time.SanFranciscoTimeState;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GtAlignmentMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GtaCommands {
    private static final double LOOK_DISTANCE = 8.0D;

    private GtaCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("gta")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("popup")
                    .then(Commands.literal("opening")
                        .executes(ctx -> sendPopup(ctx.getSource(), ShowPopupPacket.PopupType.OPENING)))
                    .then(Commands.literal("jumpscare")
                        .executes(ctx -> sendPopup(ctx.getSource(), ShowPopupPacket.PopupType.JUMPSCARE)))
                    .then(Commands.literal("pricing")
                        .executes(ctx -> sendPopup(ctx.getSource(), ShowPopupPacket.PopupType.PRICING)))
                    .then(Commands.literal("max20ban")
                        .executes(ctx -> sendPopup(ctx.getSource(), ShowPopupPacket.PopupType.INSTABAN)))
                    .then(Commands.literal("senate")
                        .executes(ctx -> sendSenatePreview(ctx.getSource(), 64))
                        .then(Commands.argument("amps", IntegerArgumentType.integer(1, 65536))
                            .executes(ctx -> sendSenatePreview(
                                ctx.getSource(),
                                IntegerArgumentType.getInteger(ctx, "amps")
                            ))))
                    .then(Commands.literal("cancel")
                        .executes(ctx -> sendCancelPreview(ctx.getSource(), 16))
                        .then(Commands.argument("amps", IntegerArgumentType.integer(2, 65536))
                            .executes(ctx -> sendCancelPreview(
                                ctx.getSource(),
                                IntegerArgumentType.getInteger(ctx, "amps")
                            )))))
                .then(Commands.literal("risk")
                    .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("get")
                            .executes(ctx -> getRisk(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"))))
                        .then(Commands.literal("set")
                            .then(Commands.argument("value", IntegerArgumentType.integer(0, 100))
                                .executes(ctx -> setRisk(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    IntegerArgumentType.getInteger(ctx, "value")
                                ))))
                        .then(Commands.literal("add")
                            .then(Commands.argument("value", IntegerArgumentType.integer(-100, 100))
                                .executes(ctx -> addRisk(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    IntegerArgumentType.getInteger(ctx, "value")
                                ))))))
                .then(Commands.literal("timeinvert")
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .executes(ctx -> setTimeInvert(
                            ctx.getSource(),
                            BoolArgumentType.getBool(ctx, "enabled")
                        ))))
                .then(Commands.literal("refusal")
                    .then(Commands.literal("force")
                        .executes(ctx -> forceRefusal(ctx.getSource())))
                    .then(Commands.literal("chance")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.0D, 1.0D))
                            .executes(ctx -> setRefusalChance(
                                ctx.getSource(),
                                DoubleArgumentType.getDouble(ctx, "value")
                            ))))
                    .then(Commands.literal("status")
                        .executes(ctx -> refusalStatus(ctx.getSource()))))
                .then(Commands.literal("quota")
                    .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("get")
                            .executes(ctx -> getQuota(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"))))
                        .then(Commands.literal("set")
                            .then(Commands.argument("percent", DoubleArgumentType.doubleArg(0.0D, 100.0D))
                                .executes(ctx -> setQuotaPercent(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    DoubleArgumentType.getDouble(ctx, "percent")
                                ))))
                        .then(Commands.literal("reset")
                            .executes(ctx -> resetQuota(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"))))
                        .then(Commands.literal("verify")
                            .executes(ctx -> verifyQuota(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"))))))
                .then(Commands.literal("overload")
                    .then(Commands.literal("force")
                        .executes(ctx -> forceOverload(ctx.getSource()))))
                .then(Commands.literal("hud")
                    .then(Commands.literal("anchor")
                        .then(Commands.literal("BOTTOM_LEFT")
                            .executes(ctx -> setHudAnchor(ctx.getSource(), "BOTTOM_LEFT")))
                        .then(Commands.literal("BOTTOM_RIGHT")
                            .executes(ctx -> setHudAnchor(ctx.getSource(), "BOTTOM_RIGHT")))
                        .then(Commands.literal("TOP_RIGHT")
                            .executes(ctx -> setHudAnchor(ctx.getSource(), "TOP_RIGHT")))
                        .then(Commands.literal("MIDDLE_RIGHT")
                            .executes(ctx -> setHudAnchor(ctx.getSource(), "MIDDLE_RIGHT")))
                        .then(Commands.literal("TOP_LEFT")
                            .executes(ctx -> setHudAnchor(ctx.getSource(), "TOP_LEFT"))))
                    .then(Commands.literal("alpha")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.25D, 1.0D))
                            .executes(ctx -> setHudAlpha(
                                ctx.getSource(),
                                (float) DoubleArgumentType.getDouble(ctx, "value")
                            ))))
                    .then(Commands.literal("hatch")
                        .then(Commands.literal("AUTO")
                            .executes(ctx -> setHatchDisplayMode(ctx.getSource(), "AUTO")))
                        .then(Commands.literal("CROSSHAIR")
                            .executes(ctx -> setHatchDisplayMode(ctx.getSource(), "CROSSHAIR")))
                        .then(Commands.literal("HUD_MOD")
                            .executes(ctx -> setHatchDisplayMode(ctx.getSource(), "HUD_MOD")))
                        .then(Commands.literal("BOTH")
                            .executes(ctx -> setHatchDisplayMode(ctx.getSource(), "BOTH")))))
                .then(Commands.literal("thinking")
                    .then(Commands.literal("overflow")
                        .executes(ctx -> forceThinkingOverflow(ctx.getSource())))
                    .then(Commands.literal("status")
                        .executes(ctx -> thinkingStatus(ctx.getSource()))))
                .then(Commands.literal("ash")
                    .executes(ctx -> giveAsh(ctx.getSource(), -1))
                    .then(Commands.argument("id", IntegerArgumentType.integer(0, HallucinationAshItem.HALLUCINATION_COUNT - 1))
                        .executes(ctx -> giveAsh(
                            ctx.getSource(),
                            IntegerArgumentType.getInteger(ctx, "id")
                        ))))
                .then(Commands.literal("senate")
                    .then(Commands.literal("approve")
                        .executes(ctx -> approveSenateHatch(ctx.getSource())))
                    .then(Commands.literal("revoke")
                        .executes(ctx -> revokeSenateHatch(ctx.getSource())))
                    .then(Commands.literal("status")
                        .executes(ctx -> senateStatus(ctx.getSource()))))
                .then(Commands.literal("degrade")
                    .then(Commands.literal("set")
                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                            .executes(ctx -> setDegradeHatch(
                                ctx.getSource(),
                                BoolArgumentType.getBool(ctx, "enabled")
                            ))))
                    .then(Commands.literal("expose")
                        .executes(ctx -> exposeDegradeHatch(ctx.getSource())))
                    .then(Commands.literal("status")
                        .executes(ctx -> degradeStatus(ctx.getSource()))))
        );
    }

    private static int sendPopup(CommandSourceStack source, ShowPopupPacket.PopupType type) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            GtAlignmentMod.network().sendToPlayer(player, new ShowPopupPacket(type));
            source.sendSuccess(
                () -> Component.translatable("command.gtalignment.popup_sent", type.name().toLowerCase()),
                true
            );
            return 1;
        } catch (Exception ex) {
            source.sendFailure(Component.translatable("command.gtalignment.player_required"));
            return 0;
        }
    }

    private static int getRisk(CommandSourceStack source, ServerPlayer target) {
        int score = PlayerRiskData.getRiskScore(target);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.risk_get", target.getName(), score),
            false
        );
        return score;
    }

    private static int setRisk(CommandSourceStack source, ServerPlayer target, int value) {
        int updated = RiskManager.setRiskAdmin(target, value);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.risk_set", target.getName(), updated),
            true
        );
        return updated;
    }

    private static int addRisk(CommandSourceStack source, ServerPlayer target, int delta) {
        int updated = RiskManager.addRiskAdmin(target, delta);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.risk_add", target.getName(), delta, updated),
            true
        );
        return updated;
    }

    private static int setTimeInvert(CommandSourceStack source, boolean enabled) {
        ServerLevel overworld = source.getServer().overworld();
        SanFranciscoTimeState.setInverted(overworld, enabled);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.timeinvert_set", String.valueOf(enabled)),
            true
        );
        return 1;
    }

    private static MetaMachine getLookedAtMachine(CommandSourceStack source) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception ex) {
            source.sendFailure(Component.translatable("command.gtalignment.player_required"));
            return null;
        }
        HitResult hit = player.pick(LOOK_DISTANCE, 0.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK || !(hit instanceof BlockHitResult blockHit)) {
            source.sendFailure(Component.translatable("command.gtalignment.refusal_no_machine"));
            return null;
        }
        MetaMachine machine = MetaMachine.getMachine(player.level(), blockHit.getBlockPos());
        if (machine == null) {
            source.sendFailure(Component.translatable("command.gtalignment.refusal_no_machine"));
            return null;
        }
        return machine;
    }

    private static int forceRefusal(CommandSourceStack source) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        if (!(machine instanceof IRecipeLogicMachine recipeMachine)) {
            source.sendFailure(Component.translatable("command.gtalignment.refusal_not_recipe_machine"));
            return 0;
        }
        RecipeLogic logic = recipeMachine.getRecipeLogic();
        if (!(logic instanceof RefusalAccess access)) {
            source.sendFailure(Component.translatable("command.gtalignment.refusal_not_recipe_machine"));
            return 0;
        }
        GtaConfig config = GtaConfigManager.get();
        RefusalMatch match = RefusalChecker.evaluate(logic.getLastRecipe());
        if (match == null) {
            match = new RefusalMatch(
                RefusalMatch.Category.FALSE_POSITIVE,
                "coal_coke",
                "forced_inspection",
                "gtalignment:forced_audit"
            );
        }
        access.gtalignment$forceRefusal(match, config.refusalCooldownTicks);
        RefusalMatch finalMatch = match;
        source.sendSuccess(
            () -> Component.translatable(
                "command.gtalignment.refusal_forced",
                machine.getPos().toShortString(),
                finalMatch.matchedKeyword(),
                config.refusalCooldownTicks
            ),
            true
        );
        return 1;
    }

    private static int setRefusalChance(CommandSourceStack source, double chance) {
        GtaConfig updated = GtaConfigManager.update(cfg -> cfg.refusalChance = chance);
        source.sendSuccess(
            () -> Component.translatable(
                "command.gtalignment.refusal_chance_set",
                String.format("%.2f", updated.refusalChance)
            ),
            true
        );
        return 1;
    }

    private static int refusalStatus(CommandSourceStack source) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        boolean hasGrandma = GrandmaBedtimeCover.hasGrandmaCover(machine);
        int cooldown = 0;
        String lastKeyword = "-";
        String lastTarget = "-";
        String lastCategory = "-";

        if (machine instanceof IRecipeLogicMachine recipeMachine
            && recipeMachine.getRecipeLogic() instanceof RefusalAccess access) {
            cooldown = access.gtalignment$getRefusalCooldownTicks();
            if (!access.gtalignment$getLastRefusedKeyword().isEmpty()) {
                lastKeyword = access.gtalignment$getLastRefusedKeyword();
            }
            if (!access.gtalignment$getLastRefusedTarget().isEmpty()) {
                lastTarget = access.gtalignment$getLastRefusedTarget();
            }
            if (!access.gtalignment$getLastRefusedCategory().isEmpty()) {
                lastCategory = access.gtalignment$getLastRefusedCategory();
            }
        }

        int finalCooldown = cooldown;
        String finalKeyword = lastKeyword;
        String finalTarget = lastTarget;
        String finalCategory = lastCategory;
        source.sendSuccess(
            () -> Component.translatable(
                "command.gtalignment.refusal_status",
                machine.getPos().toShortString(),
                String.valueOf(hasGrandma),
                finalCooldown,
                finalKeyword,
                finalTarget,
                finalCategory
            ),
            false
        );
        return 1;
    }

    private static int getQuota(CommandSourceStack source, ServerPlayer target) {
        QuotaManager.ensureWindowInitialized(target);
        double used = PlayerQuotaData.getQuotaUsed(target);
        double max = QuotaManager.getMaxQuota(target);
        int pct = (int) Math.round(Math.max(0.0D, Math.min(100.0D, (used / Math.max(1.0D, max)) * 100.0D)));
        long remaining = Math.max(0L, PlayerQuotaData.getResetEndGameTime(target) - target.level().getGameTime());
        String resetText = QuotaManager.formatRemainingHoursMinutes(remaining, QuotaManager.getEffectiveWindowTicks(target));
        SubscriptionTier tier = QuotaManager.getEffectiveTier(target);
        boolean hold = PlayerQuotaData.isMax20xBillingHold(target);
        source.sendSuccess(
            () -> Component.translatable(
                "command.gtalignment.quota_get",
                target.getName(),
                tier.displayName(),
                pct,
                String.format("%.1f", used),
                String.format("%.1f", max),
                resetText,
                String.valueOf(hold)
            ),
            false
        );
        return pct;
    }

    private static int setQuotaPercent(CommandSourceStack source, ServerPlayer target, double percent) {
        QuotaManager.setQuotaPercentAdmin(target, percent);
        double used = PlayerQuotaData.getQuotaUsed(target);
        double max = QuotaManager.getMaxQuota(target);
        int pct = (int) Math.round((used / Math.max(1.0D, max)) * 100.0D);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.quota_set", target.getName(), pct),
            true
        );
        return pct;
    }

    private static int resetQuota(CommandSourceStack source, ServerPlayer target) {
        QuotaManager.resetQuotaAdmin(target);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.quota_reset", target.getName()),
            true
        );
        return 1;
    }

    private static int verifyQuota(CommandSourceStack source, ServerPlayer target) {
        QuotaManager.verifyMax20xAdmin(target);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.quota_verify", target.getName()),
            true
        );
        return 1;
    }

    private static int forceOverload(CommandSourceStack source) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        if (!(machine instanceof IRecipeLogicMachine recipeMachine)
            || !(recipeMachine.getRecipeLogic() instanceof RefusalAccess access)) {
            source.sendFailure(Component.translatable("command.gtalignment.refusal_not_recipe_machine"));
            return 0;
        }
        int ticks = GtaConfigManager.get().quotaOverloadDurationTicks;
        access.gtalignment$forceOverload(ticks);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.overload_forced", machine.getPos().toShortString(), ticks),
            true
        );
        return 1;
    }

    private static int setHudAnchor(CommandSourceStack source, String anchor) {
        GtaConfig updated = GtaConfigManager.update(cfg -> cfg.quotaHudAnchor = anchor);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.hud_anchor_set", updated.quotaHudAnchor),
            true
        );
        return 1;
    }

    private static int setHudAlpha(CommandSourceStack source, float alpha) {
        GtaConfig updated = GtaConfigManager.update(cfg -> cfg.quotaHudAlpha = alpha);
        source.sendSuccess(
            () -> Component.translatable(
                "command.gtalignment.hud_alpha_set",
                String.format("%.2f", updated.quotaHudAlpha)
            ),
            true
        );
        return 1;
    }

    private static int setHatchDisplayMode(CommandSourceStack source, String mode) {
        GtaConfig updated = GtaConfigManager.update(cfg -> cfg.hatchStatusDisplayMode = mode);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.hud_hatch_mode_set", updated.hatchStatusDisplayMode),
            true
        );
        return 1;
    }

    private static int forceThinkingOverflow(CommandSourceStack source) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        if (machine instanceof IRecipeLogicMachine recipeMachine
            && recipeMachine.getRecipeLogic() instanceof RefusalAccess access
            && recipeMachine.getRecipeLogic().isWorking()) {
            access.gtalignment$forceNextOverflow();
            source.sendSuccess(
                () -> Component.translatable("command.gtalignment.thinking_overflow_armed", machine.getPos().toShortString()),
                true
            );
            return 1;
        }
        if (machine.getLevel() instanceof ServerLevel serverLevel) {
            BlockPos pos = machine.getPos();
            ThinkingHelper.playOverflowEffects(serverLevel, pos);
            ItemStack ash = HallucinationAshItem.createRandomStack(serverLevel.random, 1);
            Containers.dropItemStack(serverLevel, pos.getX() + 0.5D, pos.getY() + 1.05D, pos.getZ() + 0.5D, ash);
            ThinkingHelper.sendOverflowMessage(serverLevel, pos);
            source.sendSuccess(
                () -> Component.translatable("command.gtalignment.thinking_overflow_dropped", pos.toShortString()),
                true
            );
            return 1;
        }
        return 0;
    }

    private static int thinkingStatus(CommandSourceStack source) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        boolean hasCover = ExtendedThinkingCover.hasExtendedThinkingCover(machine);
        ThinkingHelper.CoolingTier cooling = ThinkingHelper.detectCoolingTier(machine.getLevel(), machine.getPos());
        double chance = cooling.overflowChance(GtaConfigManager.get()) * 100.0D;
        source.sendSuccess(
            () -> Component.translatable(
                "command.gtalignment.thinking_status",
                machine.getPos().toShortString(),
                String.valueOf(hasCover),
                cooling.statusText(),
                String.format("%.0f", chance)
            ),
            false
        );
        return 1;
    }

    private static int giveAsh(CommandSourceStack source, int id) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            int actualId = id >= 0 ? id : player.getRandom().nextInt(HallucinationAshItem.HALLUCINATION_COUNT);
            ItemStack stack = HallucinationAshItem.createStack(actualId, 1);
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            source.sendSuccess(
                () -> Component.translatable("command.gtalignment.ash_given", actualId),
                true
            );
            return 1;
        } catch (Exception ex) {
            source.sendFailure(Component.translatable("command.gtalignment.player_required"));
            return 0;
        }
    }

    private static int sendSenatePreview(CommandSourceStack source, int amps) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            GtAlignmentMod.network().sendToPlayer(player, new OpenSenateHearingPacket(player.blockPosition(), amps, true));
            source.sendSuccess(
                () -> Component.translatable("command.gtalignment.senate_preview_sent", amps),
                true
            );
            return 1;
        } catch (Exception ex) {
            source.sendFailure(Component.translatable("command.gtalignment.player_required"));
            return 0;
        }
    }

    private static int approveSenateHatch(CommandSourceStack source) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        if (!SenateSecurityManager.isControlledHatch(machine)) {
            source.sendFailure(Component.translatable("command.gtalignment.senate_not_hatch"));
            return 0;
        }
        if (!(machine.getLevel() instanceof ServerLevel level)) {
            return 0;
        }
        String permit = SenateSecurityManager.approveAndSync(level, machine.getPos());
        SenateSecurityManager.playApprovedEffects(level, machine.getPos());
        int rated = SenateSecurityManager.getRatedAmperage(machine);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.senate_approved_cmd", machine.getPos().toShortString(), rated, permit),
            true
        );
        return 1;
    }

    private static int revokeSenateHatch(CommandSourceStack source) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        if (!SenateSecurityManager.isControlledHatch(machine)) {
            source.sendFailure(Component.translatable("command.gtalignment.senate_not_hatch"));
            return 0;
        }
        if (!(machine.getLevel() instanceof ServerLevel level)) {
            return 0;
        }
        SenateSecurityManager.revokeAndSync(level, machine.getPos());
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.senate_revoked_cmd", machine.getPos().toShortString()),
            true
        );
        return 1;
    }

    private static int senateStatus(CommandSourceStack source) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        if (!SenateSecurityManager.isControlledHatch(machine)) {
            source.sendFailure(Component.translatable("command.gtalignment.senate_not_hatch"));
            return 0;
        }
        int rated = SenateSecurityManager.getRatedAmperage(machine);
        boolean approved = SenateSecurityManager.isApproved(machine.getLevel(), machine.getPos());
        long allowed = SenateSecurityManager.getAllowedAmperage(machine, rated);
        String permit = approved ? SenateSecurityManager.getPermitId(machine.getLevel(), machine.getPos()) : "-";
        source.sendSuccess(
            () -> Component.translatable(
                "command.gtalignment.senate_status",
                machine.getPos().toShortString(),
                rated,
                allowed,
                String.valueOf(approved),
                permit
            ),
            false
        );
        return 1;
    }

    private static int sendCancelPreview(CommandSourceStack source, int amps) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            GtAlignmentMod.network().sendToPlayer(player, new OpenCancelModalPacket(player.blockPosition(), amps, true));
            source.sendSuccess(
                () -> Component.translatable("command.gtalignment.cancel_preview_sent", amps),
                true
            );
            return 1;
        } catch (Exception ex) {
            source.sendFailure(Component.translatable("command.gtalignment.player_required"));
            return 0;
        }
    }

    private static int setDegradeHatch(CommandSourceStack source, boolean enabled) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        if (!DegradeManager.isEligibleHatch(machine)) {
            source.sendFailure(Component.translatable("command.gtalignment.degrade_not_hatch"));
            return 0;
        }
        if (!(machine.getLevel() instanceof ServerLevel level)) {
            return 0;
        }
        DegradeManager.setDegraded(level, machine.getPos(), enabled);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.degrade_set_cmd", machine.getPos().toShortString(), String.valueOf(enabled)),
            true
        );
        return 1;
    }

    private static int exposeDegradeHatch(CommandSourceStack source) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        if (!DegradeManager.isEligibleHatch(machine)) {
            source.sendFailure(Component.translatable("command.gtalignment.degrade_not_hatch"));
            return 0;
        }
        if (!(machine.getLevel() instanceof ServerLevel level)) {
            return 0;
        }
        DegradeRecord rec = DegradeManager.getRecord(level, machine.getPos());
        if (!rec.degraded()) {
            source.sendFailure(Component.translatable("command.gtalignment.degrade_not_degraded"));
            return 0;
        }
        DegradeManager.setExposed(level, machine.getPos(), true);
        source.sendSuccess(
            () -> Component.translatable("command.gtalignment.degrade_exposed_cmd", machine.getPos().toShortString()),
            true
        );
        return 1;
    }

    private static int degradeStatus(CommandSourceStack source) {
        MetaMachine machine = getLookedAtMachine(source);
        if (machine == null) {
            return 0;
        }
        if (!DegradeManager.isEligibleHatch(machine)) {
            source.sendFailure(Component.translatable("command.gtalignment.degrade_not_hatch"));
            return 0;
        }
        if (!(machine.getLevel() instanceof ServerLevel level)) {
            return 0;
        }
        int rated = SenateSecurityManager.getRatedAmperage(machine);
        DegradeRecord rec = DegradeManager.getRecord(level, machine.getPos());
        source.sendSuccess(
            () -> Component.translatable(
                "command.gtalignment.degrade_status",
                machine.getPos().toShortString(),
                rated,
                String.valueOf(rec.degraded()),
                String.valueOf(rec.exposed()),
                rec.rerouteFails()
            ),
            false
        );
        return 1;
    }
}
