package com.oritong.gtalignment.item;

import com.oritong.gtalignment.client.GtaClientTooltips;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HallucinationAshItem extends Item {
    public static final String TAG_HALLUCINATION_ID = "HallucinationId";
    public static final int HALLUCINATION_COUNT = 16;

    private static final FoodProperties ASH_FOOD = new FoodProperties.Builder()
        .nutrition(1)
        .saturationMod(0.1F)
        .alwaysEat()
        .build();

    private static final List<MobEffect> EFFECT_POOL = List.of(
        MobEffects.CONFUSION,        // Nausea
        MobEffects.LEVITATION,
        MobEffects.GLOWING,
        MobEffects.BLINDNESS,
        MobEffects.MOVEMENT_SPEED    // Amplifier 2 -> Speed III
    );

    public HallucinationAshItem(Properties properties) {
        super(properties.food(ASH_FOOD));
    }

    public static ItemStack createStack(int id, int count) {
        ItemStack stack = new ItemStack(GtaItems.hallucinationAsh(), Math.max(1, count));
        setHallucinationId(stack, clampId(id));
        return stack;
    }

    public static ItemStack createRandomStack(RandomSource random, int count) {
        return createStack(random.nextInt(HALLUCINATION_COUNT), count);
    }

    public static int getHallucinationId(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_HALLUCINATION_ID)) {
            return 0;
        }
        return clampId(tag.getInt(TAG_HALLUCINATION_ID));
    }

    public static void setHallucinationId(ItemStack stack, int id) {
        stack.getOrCreateTag().putInt(TAG_HALLUCINATION_ID, clampId(id));
    }

    private static int clampId(int id) {
        return Math.max(0, Math.min(HALLUCINATION_COUNT - 1, id));
    }

    @Override
    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        // Pure hot air: burns for exactly 1 tick.
        return 1;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        ItemStack result = super.finishUsingItem(stack, level, livingEntity);
        if (!level.isClientSide && livingEntity instanceof ServerPlayer player) {
            List<MobEffect> shuffled = new ArrayList<>(EFFECT_POOL);
            Collections.shuffle(shuffled, new java.util.Random(player.getRandom().nextLong()));

            MobEffect first = shuffled.get(0);
            MobEffect second = shuffled.get(1);

            player.addEffect(buildEffectInstance(first));
            player.addEffect(buildEffectInstance(second));

            player.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable(
                    "message.gtalignment.ash_eaten_apology",
                    first.getDisplayName()
                ).withStyle(ChatFormatting.YELLOW)));
        }
        return result;
    }

    private static MobEffectInstance buildEffectInstance(MobEffect effect) {
        int amplifier = effect == MobEffects.MOVEMENT_SPEED ? 2 : 0; // Speed III
        return new MobEffectInstance(effect, 300, amplifier, false, true, true);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltipComponents,
        TooltipFlag isAdvanced
    ) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        int id = getHallucinationId(stack);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientTooltips.appendHallucinationAshTooltip(tooltipComponents, id));
    }
}
