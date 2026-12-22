package com.oritong.gtalignment.client;

import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class GtaClientDegradeState {
    private static final Set<Long> EXPOSED_HATCHES = ConcurrentHashMap.newKeySet();

    private GtaClientDegradeState() {
    }

    public static void clear() {
        EXPOSED_HATCHES.clear();
    }

    public static void replaceAll(Map<Long, Boolean> exposed) {
        EXPOSED_HATCHES.clear();
        if (exposed != null) {
            for (Map.Entry<Long, Boolean> e : exposed.entrySet()) {
                if (Boolean.TRUE.equals(e.getValue())) {
                    EXPOSED_HATCHES.add(e.getKey());
                }
            }
        }
    }

    public static void setExposed(long posLong, boolean exposed) {
        if (exposed) {
            EXPOSED_HATCHES.add(posLong);
        } else {
            EXPOSED_HATCHES.remove(posLong);
        }
    }

    public static boolean isExposed(BlockPos pos) {
        return pos != null && EXPOSED_HATCHES.contains(pos.asLong());
    }
}
