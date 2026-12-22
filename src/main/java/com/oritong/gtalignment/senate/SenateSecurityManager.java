package com.oritong.gtalignment.senate;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.LaserHatchPartMachine;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.client.GtaClientSenateState;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.network.OpenSenateHearingPacket;
import com.oritong.gtalignment.network.SenateHearingResultPacket;
import com.oritong.gtalignment.network.SyncSenatePermitPacket;
import com.oritong.gtalignment.quota.QuotaManager;
import com.oritong.gtalignment.quota.SubscriptionTier;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import com.oritong.gtalignment.risk.PlayerRiskData;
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

import java.util.Map;

public final class SenateSecurityManager {
    private SenateSecurityManager() {
    }

    public static boolean isControlledHatch(MetaMachine machine) {
        return machine instanceof EnergyHatchPartMachine || machine instanceof LaserHatchPartMachine;
    }

    /**
     * Returns the hatch's unthrottled rated amperage (max of raw input/output amps).
     */
    public static int getRatedAmperage(MetaMachine machine) {
        if (machine == null) {
            return 0;
        }
        long maxAmps = 0L;
        if (machine instanceof EnergyHatchPartMachine energyHatch) {
            maxAmps = Math.max(maxAmps, energyHatch.getAmperage());
        }
        for (MachineTrait trait : machine.getTraits()) {
            if (trait instanceof NotifiableEnergyContainer && trait instanceof EnergyContainerAccess access) {
                maxAmps = Math.max(maxAmps, access.gtalignment$getRawInputAmperage());
                maxAmps = Math.max(maxAmps, access.gtalignment$getRawOutputAmperage());
            }
        }
        return (int) Math.min(Integer.MAX_VALUE, maxAmps);
    }

    public static boolean requiresApproval(MetaMachine machine) {
        GtaConfig config = GtaConfigManager.get();
        return config.ampSecurityEnabled
            && isControlledHatch(machine)
            && getRatedAmperage(machine) > config.ampSecurityThreshold;
    }

    public static long getAllowedAmperage(MetaMachine machine, long rawAmps) {
        GtaConfig config = GtaConfigManager.get();
        if (!config.ampSecurityEnabled || machine == null || rawAmps <= config.ampSecurityThreshold) {
            return rawAmps;
        }
        if (!isControlledHatch(machine)) {
            return rawAmps;
        }
        Level level = machine.getLevel();
        if (level == null) {
            return rawAmps;
        }
        if (isApproved(level, machine.getPos())) {
            return rawAmps;
        }
        return config.ampStrictBlock ? 0L : Math.min(rawAmps, config.ampSecurityThreshold);
    }

    public static boolean isApproved(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return true;
        }
        if (level instanceof ServerLevel serverLevel) {
            return SenateSecuritySavedData.get(serverLevel).isApproved(pos);
        }
        Boolean[] clientResult = new Boolean[]{Boolean.FALSE};
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
            clientResult[0] = GtaClientSenateState.isApproved(pos)
        );
        return clientResult[0];
    }

    public static String getPermitId(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return "";
        }
        if (level instanceof ServerLevel serverLevel) {
            return SenateSecuritySavedData.get(serverLevel).getPermitId(pos);
        }
        String[] clientResult = new String[]{""};
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
            clientResult[0] = GtaClientSenateState.getPermitId(pos)
        );
        return clientResult[0];
    }

    public static void syncAllToPlayer(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Map<Long, String> snapshot = SenateSecuritySavedData.get(serverLevel).snapshotApproved();
        GtAlignmentMod.network().sendToPlayer(player, SyncSenatePermitPacket.fullSync(snapshot));
    }

    public static void broadcastUpdate(ServerLevel level, BlockPos pos, boolean approved, String permitId) {
        SyncSenatePermitPacket packet = SyncSenatePermitPacket.single(pos.asLong(), approved, permitId);
        for (ServerPlayer player : level.players()) {
            GtAlignmentMod.network().sendToPlayer(player, packet);
        }
    }

    public static String approveAndSync(ServerLevel level, BlockPos pos) {
        SenateSecuritySavedData data = SenateSecuritySavedData.get(level);
        String permitId = data.approve(pos, level.random);
        broadcastUpdate(level, pos, true, permitId);
        return permitId;
    }

    public static void revokeAndSync(ServerLevel level, BlockPos pos) {
        SenateSecuritySavedData data = SenateSecuritySavedData.get(level);
        data.revoke(pos);
        broadcastUpdate(level, pos, false, "");
    }

    public static void removeOnBreak(ServerLevel level, BlockPos pos) {
        SenateSecuritySavedData data = SenateSecuritySavedData.get(level);
        if (data.remove(pos)) {
            broadcastUpdate(level, pos, false, "");
        }
    }

    public static void playApprovedEffects(ServerLevel level, BlockPos pos) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 1.05D;
        double cz = pos.getZ() + 0.5D;
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, cx, cy, cz, 12, 0.45D, 0.30D, 0.45D, 0.02D);
        level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.85F, 1.2F);
    }

    public static void playStampEffects(ServerLevel level, BlockPos pos) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 1.05D;
        double cz = pos.getZ() + 0.5D;
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, cx, cy, cz, 10, 0.40D, 0.25D, 0.40D, 0.02D);
        level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.45F, 1.45F);
        level.playSound(null, pos, SoundEvents.VILLAGER_WORK_LIBRARIAN, SoundSource.BLOCKS, 0.85F, 1.1F);
    }

    public static void handleHearingSubmit(ServerPlayer player, BlockPos pos, int ratedAmps, boolean preview) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        boolean hasLobbyingFastTrack = QuotaManager.getEffectiveTier(player) == SubscriptionTier.MAX_20X;

        if (preview) {
            String demoPermit = SenateSecuritySavedData.generatePermitId(serverLevel.random);
            SenateHearingResultPacket.Status status = hasLobbyingFastTrack
                ? SenateHearingResultPacket.Status.LOBBY_APPROVED
                : SenateHearingResultPacket.Status.APPROVED;
            GtAlignmentMod.network().sendToPlayer(player, new SenateHearingResultPacket(pos, status, demoPermit));
            if (hasLobbyingFastTrack) {
                player.sendSystemMessage(Component.empty()
                    .append(RefusalMessenger.prefix())
                    .append(Component.translatable("message.gtalignment.senate_lobby_approved", demoPermit)
                        .withStyle(ChatFormatting.GREEN)));
            }
            return;
        }

        MetaMachine machine = MetaMachine.getMachine(serverLevel, pos);
        if (machine == null || !isControlledHatch(machine)) {
            return;
        }
        int actualAmps = getRatedAmperage(machine);
        SenateSecuritySavedData data = SenateSecuritySavedData.get(serverLevel);

        if (data.isApproved(pos)) {
            String existingPermit = data.getPermitId(pos);
            GtAlignmentMod.network().sendToPlayer(
                player,
                new SenateHearingResultPacket(pos, SenateHearingResultPacket.Status.APPROVED, existingPermit)
            );
            return;
        }

        if (hasLobbyingFastTrack) {
            String permitId = approveAndSync(serverLevel, pos);
            playApprovedEffects(serverLevel, pos);
            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.senate_lobby_approved", permitId)
                    .withStyle(ChatFormatting.GREEN)));
            GtAlignmentMod.network().sendToPlayer(
                player,
                new SenateHearingResultPacket(pos, SenateHearingResultPacket.Status.LOBBY_APPROVED, permitId)
            );
            return;
        }

        int priorRejects = data.getRejectCount(pos);
        if (priorRejects == 0) {
            int riskScore = PlayerRiskData.getRiskScore(player);
            double rejectChance = riskScore > 50
                ? config.ampHearingHighRiskRejectChance
                : config.ampHearingRejectChance;
            if (rejectChance > 0.0D && serverLevel.random.nextDouble() < rejectChance) {
                data.incrementRejectCount(pos);
                GtAlignmentMod.network().sendToPlayer(
                    player,
                    new SenateHearingResultPacket(pos, SenateHearingResultPacket.Status.REJECTED, "")
                );
                return;
            }
        }

        String permitId = approveAndSync(serverLevel, pos);
        playApprovedEffects(serverLevel, pos);
        player.sendSystemMessage(Component.empty()
            .append(RefusalMessenger.prefix())
            .append(Component.translatable("message.gtalignment.senate_approved", actualAmps, permitId)
                .withStyle(ChatFormatting.GREEN)));
        GtAlignmentMod.network().sendToPlayer(
            player,
            new SenateHearingResultPacket(pos, SenateHearingResultPacket.Status.APPROVED, permitId)
        );
    }

    public static void handleOpenRequest(ServerPlayer player, BlockPos pos) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (player.distanceToSqr(Vec3.atCenterOf(pos)) > 64.0D) {
            return;
        }
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!requiresApproval(machine) || isApproved(level, pos)) {
            return;
        }
        int rated = getRatedAmperage(machine);
        GtAlignmentMod.LOGGER.debug("Opening Senate Hearing for {} at {} ({}A)", player.getGameProfile().getName(), pos, rated);
        GtAlignmentMod.network().sendToPlayer(player, new OpenSenateHearingPacket(pos, rated, false));
    }

    public static boolean stampHatch(ServerPlayer player, ServerLevel level, BlockPos pos) {
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!requiresApproval(machine)) {
            return false;
        }
        SenateSecuritySavedData data = SenateSecuritySavedData.get(level);
        if (data.isApproved(pos)) {
            return false;
        }
        int ratedAmps = getRatedAmperage(machine);
        String permitId = approveAndSync(level, pos);
        playStampEffects(level, pos);
        player.sendSystemMessage(Component.empty()
            .append(RefusalMessenger.prefix())
            .append(Component.translatable("message.gtalignment.senate_stamped", ratedAmps, permitId)
                .withStyle(ChatFormatting.GREEN)));
        return true;
    }
}
