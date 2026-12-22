package com.oritong.gtalignment.degrade;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.client.GtaClientDegradeState;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.network.OpenCancelModalPacket;
import com.oritong.gtalignment.network.SyncDegradeStatePacket;
import com.oritong.gtalignment.quota.QuotaManager;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import com.oritong.gtalignment.risk.RiskManager;
import com.oritong.gtalignment.senate.SenateSecurityManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public final class DegradeManager {
    private DegradeManager() {
    }

    public static boolean isEligibleHatch(MetaMachine machine) {
        return SenateSecurityManager.isControlledHatch(machine)
            && SenateSecurityManager.getRatedAmperage(machine) > 1;
    }

    public static boolean isDegraded(MetaMachine machine) {
        GtaConfig config = GtaConfigManager.get();
        if (!config.degradeEnabled || machine == null || !(machine.getLevel() instanceof ServerLevel serverLevel)) {
            return false;
        }
        if (!isEligibleHatch(machine)) {
            return false;
        }
        return DegradeSavedData.get(serverLevel).getRecord(machine.getPos()).degraded();
    }

    public static boolean isExposedDegraded(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        if (level instanceof ServerLevel serverLevel) {
            DegradeRecord rec = DegradeSavedData.get(serverLevel).getRecord(pos);
            return rec.degraded() && rec.exposed();
        }
        Boolean[] out = new Boolean[]{Boolean.FALSE};
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
            out[0] = GtaClientDegradeState.isExposed(pos)
        );
        return out[0];
    }

    public static DegradeRecord getRecord(ServerLevel level, BlockPos pos) {
        return DegradeSavedData.get(level).getRecord(pos);
    }

    public static void setDegraded(ServerLevel level, BlockPos pos, boolean degraded) {
        DegradeSavedData data = DegradeSavedData.get(level);
        if (degraded) {
            DegradeRecord prev = data.getRecord(pos);
            DegradeRecord next = new DegradeRecord(true, prev.exposed(), prev.rerouteFails());
            data.setRecord(pos, next);
            broadcastSingle(level, pos, next.degraded() && next.exposed());
        } else {
            data.setRecord(pos, DegradeRecord.empty());
            broadcastSingle(level, pos, false);
        }
    }

    public static void setExposed(ServerLevel level, BlockPos pos, boolean exposed) {
        DegradeSavedData data = DegradeSavedData.get(level);
        DegradeRecord prev = data.getRecord(pos);
        if (!prev.degraded()) {
            return;
        }
        DegradeRecord next = new DegradeRecord(true, exposed, prev.rerouteFails());
        data.setRecord(pos, next);
        broadcastSingle(level, pos, exposed);
    }

    public static void removeOnBreak(ServerLevel level, BlockPos pos) {
        if (DegradeSavedData.get(level).remove(pos)) {
            broadcastSingle(level, pos, false);
        }
    }

    public static void syncAllToPlayer(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        GtAlignmentMod.network().sendToPlayer(
            player,
            SyncDegradeStatePacket.fullSync(DegradeSavedData.get(level).snapshotExposed())
        );
    }

    public static void broadcastSingle(ServerLevel level, BlockPos pos, boolean exposed) {
        SyncDegradeStatePacket packet = SyncDegradeStatePacket.single(pos.asLong(), exposed);
        for (ServerPlayer player : level.players()) {
            GtAlignmentMod.network().sendToPlayer(player, packet);
        }
    }

    public static void handleDetect(ServerPlayer player, ServerLevel level, BlockPos pos) {
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!isEligibleHatch(machine)) {
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_not_hatch")
                    .withStyle(ChatFormatting.GRAY)));
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        double cost = config.quotaBaseMax * config.degradeProbeQuotaRatio;
        if (!QuotaManager.consumeExactQuota(player, cost)) {
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_probe_429")
                    .withStyle(ChatFormatting.RED)));
            return;
        }

        int rated = SenateSecurityManager.getRatedAmperage(machine);
        DegradeSavedData data = DegradeSavedData.get(level);
        DegradeRecord rec = data.getRecord(pos);
        int q = level.random.nextInt(3);

        Component question = q == 2
            ? Component.translatable("message.gtalignment.degrade_q.2", rated)
            : Component.translatable("message.gtalignment.degrade_q." + q);
        Component answer;
        if (rec.degraded()) {
            answer = Component.translatable("message.gtalignment.degrade_a_bad." + q).withStyle(ChatFormatting.RED);
        } else {
            answer = (q == 2
                ? Component.translatable("message.gtalignment.degrade_a_ok.2", rated)
                : Component.translatable("message.gtalignment.degrade_a_ok." + q)).withStyle(ChatFormatting.GREEN);
        }

        player.sendSystemMessage(Component.empty()
            .append(RefusalMessenger.prefix())
            .append(Component.literal("Q: ").withStyle(ChatFormatting.GOLD))
            .append(question.copy().withStyle(ChatFormatting.WHITE)));
        player.sendSystemMessage(Component.empty()
            .append(RefusalMessenger.prefix())
            .append(Component.literal("A: ").withStyle(ChatFormatting.AQUA))
            .append(answer));

        if (rec.degraded()) {
            if (!rec.exposed()) {
                data.setRecord(pos, new DegradeRecord(true, true, rec.rerouteFails()));
                broadcastSingle(level, pos, true);
            }
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 0.9F, 0.65F);
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_exposed_alert", rated)
                    .withStyle(ChatFormatting.RED)));
        } else {
            level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.7F, 1.35F);
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_healthy", rated, rated)
                    .withStyle(ChatFormatting.GREEN)));
        }
    }

    public static void handleReroute(ServerPlayer player, ServerLevel level, BlockPos pos) {
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!isEligibleHatch(machine)) {
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_not_hatch")
                    .withStyle(ChatFormatting.GRAY)));
            return;
        }
        DegradeSavedData data = DegradeSavedData.get(level);
        DegradeRecord rec = data.getRecord(pos);
        if (!rec.degraded()) {
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_reroute_healthy")
                    .withStyle(ChatFormatting.GREEN)));
            return;
        }
        if (!rec.exposed()) {
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_reroute_detect_first")
                    .withStyle(ChatFormatting.YELLOW)));
            return;
        }

        GtaConfig config = GtaConfigManager.get();
        double cost = config.quotaBaseMax * config.degradeRerouteQuotaRatio;
        if (!QuotaManager.consumeExactQuota(player, cost)) {
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_probe_429")
                    .withStyle(ChatFormatting.RED)));
            return;
        }

        int rated = SenateSecurityManager.getRatedAmperage(machine);
        boolean guaranteed = rec.rerouteFails() >= 1;
        boolean success = guaranteed || level.random.nextDouble() < config.degradeRerouteSuccessChance;
        if (success) {
            data.setRecord(pos, DegradeRecord.empty());
            broadcastSingle(level, pos, false);
            playRestoredEffects(level, pos);
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_reroute_success", rated)
                    .withStyle(ChatFormatting.GREEN)));
        } else {
            data.setRecord(pos, new DegradeRecord(true, true, rec.rerouteFails() + 1));
            level.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.85F, 0.9F);
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_reroute_fail")
                    .withStyle(ChatFormatting.GOLD)));
        }
    }

    public static void handleOpenCancelRequest(ServerPlayer player, BlockPos pos) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (player.distanceToSqr(Vec3.atCenterOf(pos)) > 64.0D) {
            return;
        }
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!isEligibleHatch(machine)) {
            return;
        }
        // Respect Module 5 priority if the hatch is still unapproved >16A.
        if (SenateSecurityManager.requiresApproval(machine) && !SenateSecurityManager.isApproved(level, pos)) {
            return;
        }
        DegradeRecord rec = getRecord(level, pos);
        if (!rec.degraded() || !rec.exposed()) {
            return;
        }
        int rated = SenateSecurityManager.getRatedAmperage(machine);
        GtAlignmentMod.network().sendToPlayer(player, new OpenCancelModalPacket(pos, rated, false));
    }

    public static void handleConfirmCancel(ServerPlayer player, BlockPos pos, boolean actuallyCancel, boolean preview) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (!actuallyCancel) {
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.degrade_kept_int2")
                    .withStyle(ChatFormatting.YELLOW)));
            return;
        }

        GtaConfig config = GtaConfigManager.get();
        int rated = 16;
        if (!preview) {
            MetaMachine machine = MetaMachine.getMachine(level, pos);
            if (!isEligibleHatch(machine)) {
                return;
            }
            rated = SenateSecurityManager.getRatedAmperage(machine);
            DegradeSavedData data = DegradeSavedData.get(level);
            DegradeRecord rec = data.getRecord(pos);
            if (!rec.degraded()) {
                return;
            }
            data.setRecord(pos, DegradeRecord.empty());
            broadcastSingle(level, pos, false);
            playRestoredEffects(level, pos);
        }

        Component msg = Component.empty()
            .append(RefusalMessenger.prefix())
            .append(Component.translatable("message.gtalignment.degrade_cancel_fixed", rated)
                .withStyle(ChatFormatting.GREEN));

        if (!preview && config.degradeCancelRiskAmount > 0
            && config.degradeCancelRiskChance > 0.0D
            && level.random.nextDouble() < config.degradeCancelRiskChance) {
            RiskManager.addRisk(player, config.degradeCancelRiskAmount);
            msg = msg.copy().append(
                Component.translatable("message.gtalignment.degrade_cancel_risk_note", config.degradeCancelRiskAmount)
                    .withStyle(ChatFormatting.GRAY)
            );
        }
        player.sendSystemMessage(msg);
    }

    private static void playRestoredEffects(ServerLevel level, BlockPos pos) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 1.05D;
        double cz = pos.getZ() + 0.5D;
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, cx, cy, cz, 12, 0.45D, 0.30D, 0.45D, 0.02D);
        level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.85F, 1.3F);
    }
}
