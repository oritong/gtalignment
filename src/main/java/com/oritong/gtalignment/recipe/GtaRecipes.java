package com.oritong.gtalignment.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.item.GtaItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Consumer;

public final class GtaRecipes {
    private GtaRecipes() {
    }

    public static void register(Consumer<FinishedRecipe> provider) {
        Item luvEmitter = requireGtItem("luv_emitter");
        Item zpmFieldGenerator = requireGtItem("zpm_field_generator");
        Item advancedSmdTransistor = requireGtItem("advanced_smd_transistor");
        Item advancedSmdCapacitor = requireGtItem("advanced_smd_capacitor");

        // Note: GTDynamicDataPack only exposes gtceu/minecraft/forge (+ @GTAddon domains) in SERVER_DOMAINS,
        // so GT dynamic recipes MUST use the "gtceu" namespace to be loaded by RecipeManager and shown in JEI/EMI.
        // 1. Pro Chip (HV Assembler; also craftable via workbench JSON)
        GTRecipeTypes.ASSEMBLER_RECIPES
            .recipeBuilder(new ResourceLocation("gtceu", "gtalignment_pro_chip"))
            .inputItems(CustomTags.HV_CIRCUITS, 2)
            .inputItems(TagPrefix.plate, GTMaterials.Gold, 4)
            .inputItems(Items.EMERALD, 4)
            .inputItems(Items.PAPER, 2)
            .inputFluids(GTMaterials.SolderingAlloy, 288)
            .outputItems(GtaItems.proChip())
            .duration(200)
            .EUt(GTValues.VA[GTValues.HV])
            .save(provider);

        // 2. Max 5x Chip (LuV Assembler)
        GTRecipeTypes.ASSEMBLER_RECIPES
            .recipeBuilder(new ResourceLocation("gtceu", "gtalignment_max_5x_chip"))
            .inputItems(GtaItems.proChip(), 1)
            .inputItems(CustomTags.LuV_CIRCUITS, 2)
            .inputItems(TagPrefix.plate, GTMaterials.Osmiridium, 4)
            .inputItems(Items.EMERALD_BLOCK, 16)
            .inputItems(luvEmitter, 2)
            .inputFluids(GTMaterials.Gold, 1440)
            .outputItems(GtaItems.max5xChip())
            .duration(400)
            .EUt(GTValues.VA[GTValues.LuV])
            .save(provider);

        // 3. Max 20x Chip (ZPM Assembly Line, chained from Max 5x Chip)
        GTRecipeTypes.ASSEMBLY_LINE_RECIPES
            .recipeBuilder(new ResourceLocation("gtceu", "gtalignment_max_20x_chip"))
            .inputItems(GtaItems.max5xChip(), 1)
            .inputItems(CustomTags.ZPM_CIRCUITS, 4)
            .inputItems(zpmFieldGenerator, 4)
            .inputItems(TagPrefix.plate, GTMaterials.NaquadahAlloy, 16)
            .inputItems(Items.EMERALD_BLOCK, 64)
            .inputItems(Items.NETHER_STAR, 8)
            .inputItems(advancedSmdTransistor, 32)
            .inputItems(advancedSmdCapacitor, 32)
            .inputFluids(GTMaterials.Polybenzimidazole, 4000)
            .inputFluids(GTMaterials.SolderingAlloy, 2880)
            .inputFluids(GTMaterials.Gold, 2880)
            .outputItems(GtaItems.max20xChip())
            .scannerResearch(b -> b
                .researchStack(new ItemStack(GtaItems.max5xChip()))
                .duration(1200)
                .EUt(GTValues.VA[GTValues.HV]))
            .duration(1200)
            .EUt(GTValues.VA[GTValues.ZPM])
            .save(provider);

        // 4. Extended Thinking Cover (HV Assembler)
        GTRecipeTypes.ASSEMBLER_RECIPES
            .recipeBuilder(new ResourceLocation("gtceu", "gtalignment_extended_thinking_cover"))
            .inputItems(CustomTags.HV_CIRCUITS, 2)
            .inputItems(Items.BLUE_ICE, 2)
            .inputItems(Items.REDSTONE_BLOCK, 4)
            .inputItems(Items.PAPER, 2)
            .inputFluids(GTMaterials.SolderingAlloy, 288)
            .outputItems(GtaItems.extendedThinkingCover())
            .duration(200)
            .EUt(GTValues.VA[GTValues.HV])
            .save(provider);

        // 5. Senate Approval Stamp (IV Assembler)
        GTRecipeTypes.ASSEMBLER_RECIPES
            .recipeBuilder(new ResourceLocation("gtceu", "gtalignment_senate_approval_stamp"))
            .inputItems(CustomTags.IV_CIRCUITS, 2)
            .inputItems(TagPrefix.plate, GTMaterials.Gold, 4)
            .inputItems(Items.RED_DYE, 2)
            .inputItems(Items.PAPER, 2)
            .inputFluids(GTMaterials.SolderingAlloy, 288)
            .outputItems(GtaItems.senateApprovalStamp())
            .duration(200)
            .EUt(GTValues.VA[GTValues.IV])
            .save(provider);
    }

    private static Item requireGtItem(String path) {
        ResourceLocation id = new ResourceLocation("gtceu", path);
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item == Items.AIR) {
            throw new IllegalStateException("Missing required GTCEu item: " + id);
        }
        return item;
    }
}
