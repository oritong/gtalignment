package com.oritong.gtalignment.item;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.common.item.CoverPlaceBehavior;
import com.oritong.chocomocha_core.api.registry.ChocoRegistries;
import com.oritong.chocomocha_core.api.registry.ModRegistry;
import com.oritong.chocomocha_core.api.registry.RegistryEntry;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.cover.GtaCovers;
import com.oritong.gtalignment.quota.SubscriptionTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;

public final class GtaItems {
    private static ModRegistry<Item> items;
    private static ModRegistry<CreativeModeTab> creativeTabs;
    private static RegistryEntry<Item> grandmaBedtimeCover;
    private static RegistryEntry<Item> apiOverageBill;
    private static RegistryEntry<Item> proChip;
    private static RegistryEntry<Item> max5xChip;
    private static RegistryEntry<Item> max20xChip;
    private static RegistryEntry<Item> extendedThinkingCover;
    private static RegistryEntry<Item> hallucinationAsh;
    private static RegistryEntry<Item> senateApprovalStamp;
    private static RegistryEntry<Item> fingerprintProbe;

    private GtaItems() {
    }

    public static void register(IEventBus modBus) {
        if (items != null) {
            return;
        }
        items = ChocoRegistries.items(GtAlignmentMod.MOD_ID);
        grandmaBedtimeCover = items.register(
            "grandma_bedtime_recipe_cover",
            () -> new GrandmaBedtimeCoverItem(new Item.Properties())
        );
        apiOverageBill = items.register(
            "api_overage_bill",
            () -> new ApiOverageBillItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON))
        );
        proChip = items.register(
            "pro_chip",
            () -> new SubscriptionChipItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON), SubscriptionTier.PRO)
        );
        max5xChip = items.register(
            "max_5x_chip",
            () -> new SubscriptionChipItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE), SubscriptionTier.MAX_5X)
        );
        max20xChip = items.register(
            "max_20x_chip",
            () -> new SubscriptionChipItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC), SubscriptionTier.MAX_20X)
        );
        extendedThinkingCover = items.register(
            "extended_thinking_cover",
            () -> new ExtendedThinkingCoverItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON))
        );
        hallucinationAsh = items.register(
            "hallucination_ash",
            () -> new HallucinationAshItem(new Item.Properties().stacksTo(64))
        );
        senateApprovalStamp = items.register(
            "senate_approval_stamp",
            () -> new SenateApprovalStampItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE))
        );
        fingerprintProbe = items.register(
            "fingerprint_probe",
            () -> new FingerprintProbeItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON))
        );
        items.register();

        creativeTabs = ChocoRegistries.creativeTabs(GtAlignmentMod.MOD_ID);
        creativeTabs.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.gtalignment"))
            .icon(() -> new ItemStack(max20xChip.get()))
            .displayItems((parameters, output) -> {
                output.accept(grandmaBedtimeCover.get());
                output.accept(apiOverageBill.get());
                output.accept(proChip.get());
                output.accept(max5xChip.get());
                output.accept(max20xChip.get());
                output.accept(extendedThinkingCover.get());
                output.accept(HallucinationAshItem.createStack(0, 1));
                output.accept(senateApprovalStamp.get());
                output.accept(fingerprintProbe.get());
            })
            .build());
        creativeTabs.register();

        modBus.addListener(GtaItems::attachCoverBehaviors);
    }

    private static void attachCoverBehaviors(FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> {
            if (grandmaBedtimeCover() instanceof ComponentItem componentItem) {
                componentItem.attachComponents(new CoverPlaceBehavior(GtaCovers.grandmaBedtimeRecipe()));
            }
            if (proChip() instanceof ComponentItem componentItem) {
                componentItem.attachComponents(new CoverPlaceBehavior(GtaCovers.proChip()));
            }
            if (max5xChip() instanceof ComponentItem componentItem) {
                componentItem.attachComponents(new CoverPlaceBehavior(GtaCovers.max5xChip()));
            }
            if (max20xChip() instanceof ComponentItem componentItem) {
                componentItem.attachComponents(new CoverPlaceBehavior(GtaCovers.max20xChip()));
            }
            if (extendedThinkingCover() instanceof ComponentItem componentItem) {
                componentItem.attachComponents(new CoverPlaceBehavior(GtaCovers.extendedThinking()));
            }
        });
    }

    public static Item grandmaBedtimeCover() {
        return require(grandmaBedtimeCover);
    }

    public static Item apiOverageBill() {
        return require(apiOverageBill);
    }

    public static Item proChip() {
        return require(proChip);
    }

    public static Item max5xChip() {
        return require(max5xChip);
    }

    public static Item max20xChip() {
        return require(max20xChip);
    }

    public static Item extendedThinkingCover() {
        return require(extendedThinkingCover);
    }

    public static Item hallucinationAsh() {
        return require(hallucinationAsh);
    }

    public static Item senateApprovalStamp() {
        return require(senateApprovalStamp);
    }

    public static Item fingerprintProbe() {
        return require(fingerprintProbe);
    }

    private static Item require(RegistryEntry<Item> entry) {
        if (entry == null) {
            throw new IllegalStateException("GtaItems has not been registered yet");
        }
        return entry.get();
    }
}
