package com.oritong.gtalignment.client;

import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class GtaClientSenateState {
    private static final Map<Long, String> APPROVED_PERMITS = new ConcurrentHashMap<>();

    private GtaClientSenateState() {
    }

    public static void clear() {
        APPROVED_PERMITS.clear();
    }

    public static void replaceAll(Map<Long, String> permits) {
        APPROVED_PERMITS.clear();
        if (permits != null) {
            APPROVED_PERMITS.putAll(permits);
        }
    }

    public static void setPermit(long posLong, boolean approved, String permitId) {
        if (approved) {
            APPROVED_PERMITS.put(posLong, permitId == null ? "" : permitId);
        } else {
            APPROVED_PERMITS.remove(posLong);
        }
    }

    public static boolean isApproved(BlockPos pos) {
        return pos != null && APPROVED_PERMITS.containsKey(pos.asLong());
    }

    public static String getPermitId(BlockPos pos) {
        if (pos == null) {
            return "";
        }
        return APPROVED_PERMITS.getOrDefault(pos.asLong(), "");
    }
}
