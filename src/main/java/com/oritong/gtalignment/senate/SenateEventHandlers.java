package com.oritong.gtalignment.senate;

import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.item.GtaItems;
import com.oritong.gtalignment.network.OpenSenateHearingPacket;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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
public final class SenateEventHandlers {
    private SenateEventHandlers() {
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SenateSecurityManager.syncAllToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SenateSecurityManager.syncAllToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = event.getPos();
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!SenateSecurityManager.requiresApproval(machine)) {
            return;
        }
        if (SenateSecurityManager.isApproved(level, pos)) {
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        int rated = SenateSecurityManager.getRatedAmperage(machine);
        int restricted = Math.max(0, rated - config.ampSecurityThreshold);
        player.sendSystemMessage(Component.empty()
            .append(RefusalMessenger.prefix())
            .append(Component.translatable("message.gtalignment.senate_hatch_placed", rated, restricted)
                .withStyle(ChatFormatting.YELLOW)));
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            SenateSecurityManager.removeOnBreak(level, event.getPos());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = event.getPos();
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!SenateSecurityManager.requiresApproval(machine)) {
            return;
        }
        if (SenateSecurityManager.isApproved(level, pos)) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        // Stamp handles right-click approval directly (including sneak-right-click).
        if (!held.isEmpty() && held.is(GtaItems.senateApprovalStamp())) {
            SenateSecurityManager.stampHatch(player, level, pos);
            event.setUseBlock(Event.Result.DENY);
            event.setUseItem(Event.Result.DENY);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
        boolean sneaking = player.isShiftKeyDown() || player.isCrouching() || player.isSecondaryUseActive();
        if (!sneaking) {
            return;
        }
        if (!held.isEmpty() && (ToolHelper.is(held, GTToolType.WRENCH) || held.is(GtaItems.fingerprintProbe()))) {
            return;
        }
        int rated = SenateSecurityManager.getRatedAmperage(machine);
        GtAlignmentMod.LOGGER.debug("Server sneak-right-click triggered Senate Hearing for {} at {} ({}A)",
            player.getGameProfile().getName(), pos, rated);
        GtAlignmentMod.network().sendToPlayer(player, new OpenSenateHearingPacket(pos, rated, false));
        event.setUseBlock(Event.Result.DENY);
        event.setUseItem(Event.Result.DENY);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
