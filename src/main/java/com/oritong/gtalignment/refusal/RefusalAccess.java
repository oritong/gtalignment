package com.oritong.gtalignment.refusal;

public interface RefusalAccess {
    int gtalignment$getRefusalCooldownTicks();

    void gtalignment$forceRefusal(RefusalMatch match, int cooldownTicks);

    void gtalignment$forceOverload(int durationTicks);

    void gtalignment$forceNextOverflow();

    boolean gtalignment$isNextOverflowForced();

    String gtalignment$getLastRefusedKeyword();

    String gtalignment$getLastRefusedTarget();

    String gtalignment$getLastRefusedCategory();
}
