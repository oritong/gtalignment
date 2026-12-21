package com.oritong.gtalignment.item;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.oritong.gtalignment.client.GtaClientTooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class ExtendedThinkingCoverItem extends ComponentItem {
    public ExtendedThinkingCoverItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltipComponents,
        TooltipFlag isAdvanced
    ) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientTooltips.appendExtendedThinkingTooltip(tooltipComponents));
    }
}
