package com.oritong.gtalignment.time;

import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.network.ShowPopupPacket;
import com.oritong.gtalignment.network.SyncTimeInversionPacket;
import com.oritong.gtalignment.risk.PlayerRiskData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SanFranciscoTimeState {
    private static final Set<UUID> PENDING_NEW_WORLD_OATH = ConcurrentHashMap.newKeySet();
    private static volatile boolean clientInverted = false;
    private static volatile ServerLevel cachedOverworld = null;
    private static volatile boolean cachedServerInverted = false;

    private SanFranciscoTimeState() {
    }

    public static boolean shouldInvert(Level level) {
        if (level == null || level.dimension() != Level.OVERWORLD) {
            return false;
        }
        if (level.isClientSide) {
            return clientInverted;
        }
        if (level instanceof ServerLevel serverLevel && serverLevel == cachedOverworld) {
            return cachedServerInverted;
        }
        return false;
    }

    public static void setClientInverted(boolean inverted) {
        clientInverted = inverted;
    }

    public static boolean isClientInverted() {
        return clientInverted;
    }

    public static void onServerLevelLoad(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        SanFranciscoTimeSavedData data = SanFranciscoTimeSavedData.get(level);
        if (!data.isInitialized() && level.getGameTime() >= GtaConfigManager.get().newWorldTickWindow) {
            data.setSanFranciscoTimeInverted(false);
            data.setInitialized(true);
        }
        cachedOverworld = level;
        cachedServerInverted = data.isSanFranciscoTimeInverted();
        level.updateSkyBrightness();
    }

    public static void onServerLevelUnload(ServerLevel level) {
        if (level == cachedOverworld) {
            cachedOverworld = null;
            cachedServerInverted = false;
            PENDING_NEW_WORLD_OATH.clear();
        }
    }

    public static void onPlayerLoggedOut(UUID playerId) {
        PENDING_NEW_WORLD_OATH.remove(playerId);
    }

    public static void handleClientReport(
        ServerPlayer player,
        boolean eligibleForOpening,
        boolean alwaysShowOpening,
        boolean openingOathConfirmed
    ) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerLevel overworld = server.overworld();
        SanFranciscoTimeSavedData data = SanFranciscoTimeSavedData.get(overworld);
        long window = GtaConfigManager.get().newWorldTickWindow;
        UUID playerId = player.getUUID();

        if (openingOathConfirmed) {
            PlayerRiskData.setHasSeenOpeningPopup(player, true);
            boolean wasPendingNewWorld = PENDING_NEW_WORLD_OATH.remove(playerId);
            if (!data.isInitialized() && (wasPendingNewWorld || overworld.getGameTime() < window)) {
                PENDING_NEW_WORLD_OATH.clear();
                applyInversion(overworld, true, true);
                return;
            }
            if (!data.isInitialized() && overworld.getGameTime() >= window) {
                applyInversion(overworld, false, true);
                return;
            }
            syncToPlayer(player);
            return;
        }

        boolean seenInThisWorld = PlayerRiskData.hasSeenOpeningPopup(player);
        boolean shouldPopup = eligibleForOpening && (!seenInThisWorld || alwaysShowOpening);

        if (shouldPopup) {
            if (!data.isInitialized() && overworld.getGameTime() < window) {
                PENDING_NEW_WORLD_OATH.add(playerId);
            } else if (!data.isInitialized() && overworld.getGameTime() >= window) {
                // Existing world: protect it and never alter its day/night cycle.
                applyInversion(overworld, false, true);
            }
            GtAlignmentMod.network().sendToPlayer(player, new ShowPopupPacket(ShowPopupPacket.PopupType.OPENING));
        } else if (!data.isInitialized() && overworld.getGameTime() >= window) {
            applyInversion(overworld, false, true);
        }

        // Sync current world inversion state to this player.
        cachedOverworld = overworld;
        cachedServerInverted = data.isSanFranciscoTimeInverted();
        GtAlignmentMod.network().sendToPlayer(player, new SyncTimeInversionPacket(cachedServerInverted));
    }

    public static void setInverted(ServerLevel overworld, boolean inverted) {
        if (overworld.dimension() != Level.OVERWORLD) {
            overworld = overworld.getServer().overworld();
        }
        applyInversion(overworld, inverted, true);
    }

    public static boolean isInverted(ServerLevel overworld) {
        if (overworld.dimension() != Level.OVERWORLD) {
            overworld = overworld.getServer().overworld();
        }
        return SanFranciscoTimeSavedData.get(overworld).isSanFranciscoTimeInverted();
    }

    public static void syncToPlayer(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        boolean inverted = SanFranciscoTimeSavedData.get(server.overworld()).isSanFranciscoTimeInverted();
        cachedOverworld = server.overworld();
        cachedServerInverted = inverted;
        GtAlignmentMod.network().sendToPlayer(player, new SyncTimeInversionPacket(inverted));
    }

    private static void applyInversion(ServerLevel overworld, boolean inverted, boolean initialized) {
        SanFranciscoTimeSavedData data = SanFranciscoTimeSavedData.get(overworld);
        data.setSanFranciscoTimeInverted(inverted);
        data.setInitialized(initialized);
        cachedOverworld = overworld;
        cachedServerInverted = inverted;
        overworld.updateSkyBrightness();
        GtAlignmentMod.network().sendToAll(new SyncTimeInversionPacket(inverted));
    }
}
