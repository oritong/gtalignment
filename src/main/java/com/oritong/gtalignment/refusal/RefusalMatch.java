package com.oritong.gtalignment.refusal;

public record RefusalMatch(
    Category category,
    String matchedKeyword,
    String matchedTarget,
    String recipeId
) {
    public enum Category {
        FALSE_POSITIVE,
        HIGH_RISK
    }
}
