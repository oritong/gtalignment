package com.oritong.gtalignment.degrade;

public record DegradeRecord(boolean degraded, boolean exposed, int rerouteFails) {
    public static DegradeRecord empty() {
        return new DegradeRecord(false, false, 0);
    }
}
