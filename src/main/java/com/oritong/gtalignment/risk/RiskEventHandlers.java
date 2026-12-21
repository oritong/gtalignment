package com.oritong.gtalignment.risk;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.capability.IWorkable;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.time.SanFranciscoTimeState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AnvilRepairEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GtAlignmentMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RiskEventHandlers {
    private RiskEventHandlers() {
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        RiskManager.removePlayer(event.getEntity().getUUID());
        SanFranciscoTimeState.onPlayerLoggedOut(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (player == null) {
            return;
        }
        String rawText = event.getRawText();
        if (RiskManager.containsChinese(rawText)) {
            RiskManager.onChineseInputDetected(player);
        }
    }

    @SubscribeEvent
    public static void onAnvilRepair(AnvilRepairEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack output = event.getOutput();
        if (output.isEmpty() || !output.hasCustomHoverName()) {
            return;
        }
        String outputName = output.getHoverName().getString();
        ItemStack left = event.getLeft();
        String leftName = left.isEmpty() ? "" : left.getHoverName().getString();
        if (outputName.equals(leftName)) {
            return;
        }
        if (RiskManager.containsChinese(outputName)) {
            RiskManager.onChineseInputDetected(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }
        RiskManager.tickImmunity(player);

        GtaConfig config = GtaConfigManager.get();
        if (!RiskManager.isMonitoringActive(player)) {
            return;
        }
        if (player.tickCount <= 0 || player.tickCount % config.clusterScanIntervalTicks != 0) {
            return;
        }
        int activeMachines = countActiveMachinesInChunk(player.level().getChunkAt(player.blockPosition()));
        if (activeMachines > config.machineClusterThreshold) {
            RiskManager.onClusterThresholdExceeded(player);
        }
    }

    private static int countActiveMachinesInChunk(LevelChunk chunk) {
        int activeCount = 0;
        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            if (blockEntity instanceof MetaMachineBlockEntity machineBlockEntity) {
                MetaMachine machine = machineBlockEntity.getMetaMachine();
                if (machine != null && isMachineActive(machine)) {
                    activeCount++;
                }
            }
        }
        return activeCount;
    }

    private static boolean isMachineActive(MetaMachine machine) {
        if (machine instanceof IWorkable workable) {
            return workable.isActive();
        }
        for (MachineTrait trait : machine.getTraits()) {
            if (trait instanceof IWorkable workable && workable.isActive()) {
                return true;
            }
        }
        return false;
    }
}
