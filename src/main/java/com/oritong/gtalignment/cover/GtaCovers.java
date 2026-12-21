package com.oritong.gtalignment.cover;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.client.renderer.cover.SimpleCoverRenderer;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.quota.SubscriptionTier;
import net.minecraft.resources.ResourceLocation;

public final class GtaCovers {
    public static final ResourceLocation GRANDMA_COVER_ID =
        new ResourceLocation(GtAlignmentMod.MOD_ID, "grandma_bedtime_recipe_cover");
    public static final ResourceLocation PRO_COVER_ID =
        new ResourceLocation(GtAlignmentMod.MOD_ID, "pro_chip");
    public static final ResourceLocation MAX5X_COVER_ID =
        new ResourceLocation(GtAlignmentMod.MOD_ID, "max_5x_chip");
    public static final ResourceLocation MAX20X_COVER_ID =
        new ResourceLocation(GtAlignmentMod.MOD_ID, "max_20x_chip");
    public static final ResourceLocation EXTENDED_THINKING_COVER_ID =
        new ResourceLocation(GtAlignmentMod.MOD_ID, "extended_thinking_cover");

    private static CoverDefinition grandmaBedtimeRecipe;
    private static CoverDefinition proChip;
    private static CoverDefinition max5xChip;
    private static CoverDefinition max20xChip;
    private static CoverDefinition extendedThinking;

    private GtaCovers() {
    }

    public static void register(GTCEuAPI.RegisterEvent<ResourceLocation, CoverDefinition> event) {
        if (grandmaBedtimeRecipe == null) {
            grandmaBedtimeRecipe = new CoverDefinition(
                GRANDMA_COVER_ID,
                GrandmaBedtimeCover::new,
                () -> () -> new SimpleCoverRenderer(
                    new ResourceLocation(GtAlignmentMod.MOD_ID, "block/cover/grandma_bedtime_recipe_cover")
                )
            );
            event.register(GRANDMA_COVER_ID, grandmaBedtimeRecipe);
        }

        if (proChip == null) {
            proChip = new CoverDefinition(
                PRO_COVER_ID,
                (def, holder, side) -> new SubscriptionChipCover(def, holder, side, SubscriptionTier.PRO),
                () -> () -> new SimpleCoverRenderer(
                    new ResourceLocation(GtAlignmentMod.MOD_ID, "block/cover/pro_chip")
                )
            );
            event.register(PRO_COVER_ID, proChip);
        }

        if (max5xChip == null) {
            max5xChip = new CoverDefinition(
                MAX5X_COVER_ID,
                (def, holder, side) -> new SubscriptionChipCover(def, holder, side, SubscriptionTier.MAX_5X),
                () -> () -> new SimpleCoverRenderer(
                    new ResourceLocation(GtAlignmentMod.MOD_ID, "block/cover/max_5x_chip")
                )
            );
            event.register(MAX5X_COVER_ID, max5xChip);
        }

        if (max20xChip == null) {
            max20xChip = new CoverDefinition(
                MAX20X_COVER_ID,
                (def, holder, side) -> new SubscriptionChipCover(def, holder, side, SubscriptionTier.MAX_20X),
                () -> () -> new SimpleCoverRenderer(
                    new ResourceLocation(GtAlignmentMod.MOD_ID, "block/cover/max_20x_chip")
                )
            );
            event.register(MAX20X_COVER_ID, max20xChip);
        }

        if (extendedThinking == null) {
            extendedThinking = new CoverDefinition(
                EXTENDED_THINKING_COVER_ID,
                ExtendedThinkingCover::new,
                () -> () -> new SimpleCoverRenderer(
                    new ResourceLocation(GtAlignmentMod.MOD_ID, "block/cover/extended_thinking_cover")
                )
            );
            event.register(EXTENDED_THINKING_COVER_ID, extendedThinking);
        }
    }

    public static CoverDefinition grandmaBedtimeRecipe() {
        return require(grandmaBedtimeRecipe, "Grandma Bedtime Recipe");
    }

    public static CoverDefinition proChip() {
        return require(proChip, "Pro Chip");
    }

    public static CoverDefinition max5xChip() {
        return require(max5xChip, "Max 5x Chip");
    }

    public static CoverDefinition max20xChip() {
        return require(max20xChip, "Max 20x Chip");
    }

    public static CoverDefinition extendedThinking() {
        return require(extendedThinking, "Extended Thinking Cover");
    }

    private static CoverDefinition require(CoverDefinition def, String label) {
        if (def == null) {
            throw new IllegalStateException(label + " cover was requested before GTCEu registration");
        }
        return def;
    }
}
