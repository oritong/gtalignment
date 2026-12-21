package com.oritong.gtalignment.quota;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.item.GtaItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GtAlignmentMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class QuotaEventHandlers {
    private static final int INVENTORY_SCAN_INTERVAL_TICKS = 40; // 2 seconds

    private QuotaEventHandlers() {
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            QuotaManager.syncToPlayer(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        QuotaManager.clearPlayerSession(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            QuotaManager.clearDimensionOwners(serverLevel.dimension());
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer && !event.getLevel().isClientSide()) {
            MetaMachine machine = MetaMachine.getMachine(event.getLevel(), event.getPos());
            if (machine != null) {
                QuotaManager.recordMachineOwner(serverPlayer.level(), event.getPos(), serverPlayer.getUUID());
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer && !event.getLevel().isClientSide()) {
            MetaMachine machine = MetaMachine.getMachine(event.getLevel(), event.getPos());
            if (machine != null) {
                QuotaManager.recordMachineOwner(serverPlayer.level(), event.getPos(), serverPlayer.getUUID());
            }
        }
    }

    @SubscribeEvent
    public static void onItemPickup(PlayerEvent.ItemPickupEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            ItemStack picked = event.getStack();
            if (picked.isEmpty()) {
                return;
            }
            if (picked.is(GtaItems.max20xChip())) {
                QuotaManager.checkTierAntiCarding(serverPlayer, SubscriptionTier.MAX_20X);
            } else if (picked.is(GtaItems.max5xChip())) {
                QuotaManager.checkTierAntiCarding(serverPlayer, SubscriptionTier.MAX_5X);
            }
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
        QuotaManager.tickPlayerQuota(player);

        if (player.tickCount > 0 && player.tickCount % INVENTORY_SCAN_INTERVAL_TICKS == 0) {
            if (!PlayerQuotaData.isMax20xBillingHold(player)) {
                SubscriptionTier flagged = QuotaManager.findHighestFlaggedChipInInventory(player);
                if (flagged != null) {
                    QuotaManager.checkTierAntiCarding(player, flagged);
                }
            }
        }
    }
}
