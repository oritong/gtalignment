package com.oritong.gtalignment.mixin;

import com.gregtechceu.gtceu.common.data.GTRecipes;
import com.oritong.gtalignment.recipe.GtaRecipes;
import net.minecraft.data.recipes.FinishedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(value = GTRecipes.class, remap = false)
public abstract class GTRecipesMixin {
    @Inject(method = "recipeAddition", at = @At("TAIL"), remap = false)
    private static void gtalignment$registerAssemblyLineRecipes(Consumer<FinishedRecipe> provider, CallbackInfo ci) {
        GtaRecipes.register(provider);
    }
}
