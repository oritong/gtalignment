package com.oritong.gtalignment.item;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.oritong.gtalignment.client.GtaClientTooltips;
import com.oritong.gtalignment.quota.QuotaManager;
import com.oritong.gtalignment.quota.SubscriptionTier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class SubscriptionChipItem extends ComponentItem {
    private final SubscriptionTier tier;

    public SubscriptionChipItem(Properties properties, SubscriptionTier tier) {
        super(properties);
        this.tier = tier;
    }

    public SubscriptionTier tier() {
        return tier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && tier.requiresAntiFraudCheck()) {
            QuotaManager.checkTierAntiCarding(serverPlayer, tier);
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
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientTooltips.appendChipTooltip(tooltipComponents, tier));
    }
}
