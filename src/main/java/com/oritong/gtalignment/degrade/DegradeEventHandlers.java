package com.oritong.gtalignment.degrade;

import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.item.GtaItems;
import com.oritong.gtalignment.network.OpenCancelModalPacket;
import com.oritong.gtalignment.senate.SenateSecurityManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GtAlignmentMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DegradeEventHandlers {
    private DegradeEventHandlers() {
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            DegradeManager.syncAllToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            DegradeManager.syncAllToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        if (!config.degradeEnabled || config.degradeChance <= 0.0D) {
            return;
        }
        BlockPos pos = event.getPos();
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!DegradeManager.isEligibleHatch(machine)) {
            return;
        }
        // Silently roll quantization defect with zero chat/UI hint until probed.
        if (level.random.nextDouble() < config.degradeChance) {
            DegradeSavedData.get(level).setRecord(pos, new DegradeRecord(true, false, 0));
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            DegradeManager.removeOnBreak(level, event.getPos());
        }
    }

    // Priority LOWER than SenateEventHandlers (HIGH) so unapproved >16A hatches always open Senate Hearing first.
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        boolean sneaking = player.isShiftKeyDown() || player.isCrouching() || player.isSecondaryUseActive();
        if (!sneaking) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!held.isEmpty() && (held.is(GtaItems.fingerprintProbe())
            || held.is(GtaItems.senateApprovalStamp())
            || ToolHelper.is(held, GTToolType.WRENCH))) {
            return;
        }
        BlockPos pos = event.getPos();
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!DegradeManager.isEligibleHatch(machine)) {
            return;
        }
        if (SenateSecurityManager.requiresApproval(machine) && !SenateSecurityManager.isApproved(level, pos)) {
            return;
        }
        DegradeRecord rec = DegradeManager.getRecord(level, pos);
        if (!rec.degraded() || !rec.exposed()) {
            return;
        }
        int rated = SenateSecurityManager.getRatedAmperage(machine);
        GtAlignmentMod.network().sendToPlayer(player, new OpenCancelModalPacket(pos, rated, false));
        event.setUseBlock(Event.Result.DENY);
        event.setUseItem(Event.Result.DENY);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
