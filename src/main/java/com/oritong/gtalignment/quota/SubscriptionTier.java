package com.oritong.gtalignment.quota;

public enum SubscriptionTier {
    FREE(0, "Free", "$0 / mo", 1.0D, 1.0D, 1.0D, false),
    PRO(1, "Pro", "$20 / mo", 5.0D, 1.25D, 0.50D, false),
    MAX_5X(2, "Max 5x", "$100 / mo", 25.0D, 2.0D, 0.20D, true),
    MAX_20X(3, "Max 20x", "$200 / mo", 100.0D, 3.0D, 0.0D, true);

    private final int rank;
    private final String displayName;
    private final String priceLabel;
    private final double maxMultiplier;
    private final double recoveryMultiplier;
    private final double coverDrainMultiplier;
    private final boolean antiFraudChecked;

    SubscriptionTier(
        int rank,
        String displayName,
        String priceLabel,
        double maxMultiplier,
        double recoveryMultiplier,
        double coverDrainMultiplier,
        boolean antiFraudChecked
    ) {
        this.rank = rank;
        this.displayName = displayName;
        this.priceLabel = priceLabel;
        this.maxMultiplier = maxMultiplier;
        this.recoveryMultiplier = recoveryMultiplier;
        this.coverDrainMultiplier = coverDrainMultiplier;
        this.antiFraudChecked = antiFraudChecked;
    }

    public int rank() {
        return rank;
    }

    public String displayName() {
        return displayName;
    }

    public String priceLabel() {
        return priceLabel;
    }

    public String planWithPrice() {
        return displayName + " (" + priceLabel + ")";
    }

    public double maxMultiplier() {
        return maxMultiplier;
    }

    public double recoveryMultiplier() {
        return recoveryMultiplier;
    }

    /**
     * Multiplier applied to quota drain when this tier's chip is attached as a cover on a machine.
     * FREE = 1.0 (no reduction), PRO = 0.50 (-50%), MAX_5X = 0.20 (-80%), MAX_20X = 0.0 (-100% exempt).
     */
    public double coverDrainMultiplier() {
        return coverDrainMultiplier;
    }

    public boolean requiresAntiFraudCheck() {
        return antiFraudChecked;
    }

    public static SubscriptionTier fromOrdinalSafe(int ordinal) {
        SubscriptionTier[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return FREE;
        }
        return values[ordinal];
    }

    public static SubscriptionTier fromNameSafe(String name) {
        if (name == null || name.isBlank()) {
            return MAX_20X;
        }
        for (SubscriptionTier tier : values()) {
            if (tier.name().equalsIgnoreCase(name.trim())) {
                return tier;
            }
        }
        return MAX_20X;
    }
}
