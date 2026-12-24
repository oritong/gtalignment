package com.oritong.gtalignment.refusal;

import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RefusalMessenger {
    private static final int TERRACOTTA_RGB = 0xD97757;
    private static final long GRANDMA_EASTER_EGG_THROTTLE_TICKS = 1200L; // 60 seconds

    private static final Map<MachineKey, Long> LAST_REFUSAL_CHAT_TICK = new ConcurrentHashMap<>();
    private static final Map<MachineKey, Long> LAST_GRANDMA_CHAT_TICK = new ConcurrentHashMap<>();

    private record MachineKey(ResourceKey<Level> dimension, long posLong) {
    }

    private RefusalMessenger() {
    }

    public static void clearDimensionCache(ResourceKey<Level> dimension) {
        LAST_REFUSAL_CHAT_TICK.keySet().removeIf(key -> key.dimension().equals(dimension));
        LAST_GRANDMA_CHAT_TICK.keySet().removeIf(key -> key.dimension().equals(dimension));
    }

    public static Component prefix() {
        return Component.literal("[GT:Alignment] ")
            .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(TERRACOTTA_RGB)));
    }

    public static Component buildWaitingReason(String keyword) {
        return Component.translatable("message.gtalignment.refusal_waiting", keyword == null ? "" : keyword);
    }

    public static void sendRefusalMessage(ServerLevel level, BlockPos pos, RefusalMatch match, boolean bypassThrottle) {
        if (level == null || pos == null || match == null) {
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        long now = level.getGameTime();
        MachineKey key = new MachineKey(level.dimension(), pos.asLong());

        if (!bypassThrottle) {
            Long lastTick = LAST_REFUSAL_CHAT_TICK.get(key);
            if (lastTick != null && now - lastTick < config.refusalChatThrottleTicks) {
                return;
            }
        }
        LAST_REFUSAL_CHAT_TICK.put(key, now);

        Component body = pickRefusalBody(level.random, match);
        MutableComponent full = Component.empty().append(prefix()).append(body.copy().withStyle(ChatFormatting.GRAY));
        broadcastNearby(level, pos, config.refusalNotifyRadius, full);
    }

    public static void sendGrandmaAttachedMessage(ServerPlayer player) {
        if (player == null) {
            return;
        }
        MutableComponent full = Component.empty()
            .append(prefix())
            .append(Component.translatable("message.gtalignment.grandma_attached").withStyle(ChatFormatting.GOLD));
        player.sendSystemMessage(full);
    }

    public static void trySendGrandmaEasterEgg(ServerLevel level, BlockPos pos, RefusalMatch match) {
        if (level == null || pos == null || match == null) {
            return;
        }
        GtaConfig config = GtaConfigManager.get();
        if (config.grandmaEasterEggChance <= 0.0D) {
            return;
        }
        long now = level.getGameTime();
        MachineKey key = new MachineKey(level.dimension(), pos.asLong());
        Long lastTick = LAST_GRANDMA_CHAT_TICK.get(key);
        if (lastTick != null && now - lastTick < GRANDMA_EASTER_EGG_THROTTLE_TICKS) {
            return;
        }
        if (level.random.nextDouble() >= config.grandmaEasterEggChance) {
            return;
        }
        LAST_GRANDMA_CHAT_TICK.put(key, now);

        String displayTarget = match.matchedTarget() != null && !match.matchedTarget().isEmpty()
            ? match.matchedTarget()
            : match.recipeId();
        MutableComponent full = Component.empty()
            .append(prefix())
            .append(Component.translatable("message.gtalignment.grandma_easter_egg", displayTarget)
                .withStyle(ChatFormatting.YELLOW));
        broadcastNearby(level, pos, config.refusalNotifyRadius, full);
    }

    private static Component pickRefusalBody(RandomSource random, RefusalMatch match) {
        String kw = match.matchedKeyword() == null ? "" : match.matchedKeyword().toLowerCase();
        String target = match.matchedTarget() != null && !match.matchedTarget().isEmpty()
            ? match.matchedTarget()
            : match.recipeId();

        return switch (kw) {
            case "coal_coke", "coke_oven" -> Component.translatable(
                "message.gtalignment.refusal.coal_coke." + (1 + random.nextInt(2)),
                target
            );
            case "methane", "methanol" -> Component.translatable(
                "message.gtalignment.refusal.methane." + (1 + random.nextInt(2)),
                target
            );
            case "cracking", "cracked" -> Component.translatable(
                "message.gtalignment.refusal.cracking." + (1 + random.nextInt(2)),
                target
            );
            case "naquadah" -> Component.translatable(
                "message.gtalignment.refusal.naquadah.1",
                target
            );
            default -> Component.translatable(
                "message.gtalignment.refusal.generic." + (1 + random.nextInt(6)),
                target,
                match.matchedKeyword()
            );
        };
    }

    private static void broadcastNearby(ServerLevel level, BlockPos pos, double radius, Component message) {
        double radiusSq = radius * radius;
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.5D;
        double cz = pos.getZ() + 0.5D;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(cx, cy, cz) <= radiusSq) {
                player.sendSystemMessage(message);
            }
        }
    }
}
