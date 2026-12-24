package com.oritong.gtalignment.item;

import com.oritong.gtalignment.client.GtaClientTooltips;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class HallucinationAshItem extends Item {
    public static final String TAG_HALLUCINATION_ID = "HallucinationId";
    public static final int HALLUCINATION_COUNT = 16;
    private static final int APOLOGY_COOLDOWN_TICKS = 40;

    public HallucinationAshItem(Properties properties) {
        super(properties);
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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCooldowns().addCooldown(this, APOLOGY_COOLDOWN_TICKS);
            serverPlayer.sendSystemMessage(Component.empty()
                .append(RefusalMessenger.prefix())
                .append(Component.translatable("message.gtalignment.ash_inspect_apology")
                    .withStyle(ChatFormatting.YELLOW)));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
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
