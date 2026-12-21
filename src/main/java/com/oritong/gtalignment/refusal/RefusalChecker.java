package com.oritong.gtalignment.refusal;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class RefusalChecker {
    private RefusalChecker() {
    }

    public static RefusalMatch evaluate(GTRecipe recipe) {
        if (recipe == null) {
            return null;
        }
        GtaConfig config = GtaConfigManager.get();
        if (!config.refusalEnabled) {
            return null;
        }

        String recipeIdFull = recipe.id != null ? recipe.id.toString().toLowerCase(Locale.ROOT) : "";
        String recipeIdPath = recipe.id != null ? recipe.id.getPath().toLowerCase(Locale.ROOT) : "";

        if (isWhitelisted(config.refusalWhitelist, recipeIdFull, recipeIdPath)) {
            return null;
        }

        List<String> targets = collectTargets(recipe, recipeIdPath, recipeIdFull);
        String displayRecipeId = recipe.id != null ? recipe.id.toString() : "unknown";

        // Pool 1: AI false-positive keywords (higher priority for comedic value)
        RefusalMatch falsePositive = matchPool(
            targets,
            config.refusalFalsePositiveKeywords,
            RefusalMatch.Category.FALSE_POSITIVE,
            displayRecipeId
        );
        if (falsePositive != null) {
            return falsePositive;
        }

        // Pool 2: High-risk industrial keywords
        return matchPool(
            targets,
            config.refusalHighRiskKeywords,
            RefusalMatch.Category.HIGH_RISK,
            displayRecipeId
        );
    }

    private static boolean isWhitelisted(List<String> whitelist, String fullId, String pathId) {
        if (whitelist == null || whitelist.isEmpty()) {
            return false;
        }
        for (String rawEntry : whitelist) {
            if (rawEntry == null) {
                continue;
            }
            String entry = rawEntry.trim().toLowerCase(Locale.ROOT);
            if (entry.isEmpty()) {
                continue;
            }
            if (entry.equals(fullId) || entry.equals(pathId)) {
                return true;
            }
        }
        return false;
    }

    private static RefusalMatch matchPool(
        List<String> targets,
        List<String> keywords,
        RefusalMatch.Category category,
        String recipeId
    ) {
        if (keywords == null || keywords.isEmpty() || targets.isEmpty()) {
            return null;
        }
        for (String rawKeyword : keywords) {
            if (rawKeyword == null) {
                continue;
            }
            String keyword = rawKeyword.trim().toLowerCase(Locale.ROOT);
            if (keyword.isEmpty()) {
                continue;
            }
            for (String target : targets) {
                if (target.contains(keyword)) {
                    return new RefusalMatch(category, keyword, target, recipeId);
                }
            }
        }
        return null;
    }

    private static List<String> collectTargets(GTRecipe recipe, String recipeIdPath, String recipeIdFull) {
        List<String> targets = new ArrayList<>();
        if (!recipeIdPath.isEmpty()) {
            targets.add(recipeIdPath);
        } else if (!recipeIdFull.isEmpty()) {
            targets.add(recipeIdFull);
        }

        collectFromMap(recipe.inputs, targets);
        collectFromMap(recipe.outputs, targets);
        return targets;
    }

    private static void collectFromMap(Map<RecipeCapability<?>, List<Content>> map, List<String> targets) {
        if (map == null || map.isEmpty()) {
            return;
        }
        List<Content> itemContents = map.get(ItemRecipeCapability.CAP);
        if (itemContents != null) {
            for (Content content : itemContents) {
                if (content != null && content.content instanceof Ingredient ingredient) {
                    collectItemIngredient(ingredient, targets);
                }
            }
        }
        List<Content> fluidContents = map.get(FluidRecipeCapability.CAP);
        if (fluidContents != null) {
            for (Content content : fluidContents) {
                if (content != null && content.content instanceof FluidIngredient fluidIngredient) {
                    collectFluidIngredient(fluidIngredient, targets);
                }
            }
        }
    }

    private static void collectItemIngredient(Ingredient ingredient, List<String> targets) {
        Ingredient unwrapped = ingredient instanceof SizedIngredient sized ? sized.getInner() : ingredient;
        if (unwrapped == null) {
            return;
        }
        ItemStack[] stacks = unwrapped.getItems();
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (key != null) {
                targets.add(key.getPath().toLowerCase(Locale.ROOT));
            }
            for (TagKey<Item> tag : stack.getTags().toList()) {
                targets.add(tag.location().getPath().toLowerCase(Locale.ROOT));
            }
        }
    }

    private static void collectFluidIngredient(FluidIngredient fluidIngredient, List<String> targets) {
        if (fluidIngredient.values != null) {
            for (FluidIngredient.Value value : fluidIngredient.values) {
                if (value instanceof FluidIngredient.TagValue tagValue && tagValue.tag() != null) {
                    targets.add(tagValue.tag().location().getPath().toLowerCase(Locale.ROOT));
                } else if (value instanceof FluidIngredient.FluidValue fluidValue && fluidValue.fluid() != null) {
                    addFluid(fluidValue.fluid(), targets);
                }
            }
        }
        FluidStack[] stacks = fluidIngredient.getStacks();
        if (stacks != null) {
            for (FluidStack stack : stacks) {
                if (stack != null && !stack.isEmpty()) {
                    addFluid(stack.getFluid(), targets);
                }
            }
        }
    }

    private static void addFluid(Fluid fluid, List<String> targets) {
        ResourceLocation key = BuiltInRegistries.FLUID.getKey(fluid);
        if (key != null) {
            targets.add(key.getPath().toLowerCase(Locale.ROOT));
        }
        for (TagKey<Fluid> tag : fluid.builtInRegistryHolder().tags().toList()) {
            targets.add(tag.location().getPath().toLowerCase(Locale.ROOT));
        }
    }
}
