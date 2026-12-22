package com.oritong.gtalignment.senate;

public record SenatePermitRecord(boolean approved, String permitId, int rejectCount) {
    public static SenatePermitRecord empty() {
        return new SenatePermitRecord(false, "", 0);
    }
}
