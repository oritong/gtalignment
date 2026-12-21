package com.oritong.gtalignment.time;

import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import com.oritong.gtalignment.thinking.ThinkingHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.SleepingTimeCheckEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.level.SleepFinishedTimeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GtAlignmentMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TimeInversionEvents {
    private static final long FULL_DAY_TICKS = 24000L;
    private static final long VISUAL_NIGHT_OFFSET_TICKS = 1000L;

    private TimeInversionEvents() {
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            SanFranciscoTimeState.onServerLevelLoad(serverLevel);
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            SanFranciscoTimeState.onServerLevelUnload(serverLevel);
            RefusalMessenger.clearDimensionCache(serverLevel.dimension());
            ThinkingHelper.clearDimensionCache(serverLevel.dimension());
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            SanFranciscoTimeState.syncToPlayer(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onRightClickBed(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Level level = event.getLevel();
        if (level.isClientSide || level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (!SanFranciscoTimeState.shouldInvert(level) || !level.isNight()) {
            return;
        }
        Player player = event.getEntity();
        if (player.isShiftKeyDown() || player.isSpectator()) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BedBlock)) {
            return;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            BlockPos headPos = state.getValue(BedBlock.PART) == BedPart.HEAD
                ? pos
                : pos.relative(state.getValue(BedBlock.FACING));
            serverPlayer.setRespawnPosition(level.dimension(), headPos, serverPlayer.getYRot(), false, true);
            serverPlayer.displayClientMessage(Component.translatable("message.gtalignment.sleep_denied_noon"), true);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onSleepingTimeCheck(SleepingTimeCheckEvent event) {
        Level level = event.getEntity().level();
        if (level.dimension() != Level.OVERWORLD || !SanFranciscoTimeState.shouldInvert(level)) {
            return;
        }
        // When inverted: apparent daytime (sun up, SF night) allows sleeping;
        // apparent nighttime (moon/stars up, SF daytime) blocks sleeping.
        if (level.isDay()) {
            event.setResult(Event.Result.ALLOW);
        } else {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onSleepFinished(SleepFinishedTimeEvent event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.dimension() != Level.OVERWORLD || !SanFranciscoTimeState.shouldInvert(serverLevel)) {
            return;
        }
        long currentTime = serverLevel.getDayTime();
        long nextRawMorning = currentTime + (FULL_DAY_TICKS - Math.floorMod(currentTime, FULL_DAY_TICKS));
        // Advance to raw 1000 mod 24000 (apparent night / SF 7:00 AM morning).
        event.setTimeAddition(nextRawMorning + VISUAL_NIGHT_OFFSET_TICKS);
    }
}
