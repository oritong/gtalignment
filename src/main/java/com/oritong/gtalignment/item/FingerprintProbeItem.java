package com.oritong.gtalignment.item;

import com.oritong.gtalignment.client.GtaClientTooltips;
import com.oritong.gtalignment.degrade.DegradeManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class FingerprintProbeItem extends Item {
    public static final String TAG_MODE = "ProbeMode";
    public static final int MODE_DETECT = 0;
    public static final int MODE_REROUTE = 1;

    public FingerprintProbeItem(Properties properties) {
        super(properties);
    }

    public static int getMode(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return MODE_DETECT;
        }
        return tag.getInt(TAG_MODE) == MODE_REROUTE ? MODE_REROUTE : MODE_DETECT;
    }

    public static void setMode(ItemStack stack, int mode) {
        stack.getOrCreateTag().putInt(TAG_MODE, mode == MODE_REROUTE ? MODE_REROUTE : MODE_DETECT);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                int next = getMode(stack) == MODE_DETECT ? MODE_REROUTE : MODE_DETECT;
                setMode(stack, next);
                level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.7F, next == MODE_DETECT ? 1.1F : 1.35F);
                String key = next == MODE_DETECT
                    ? "message.gtalignment.probe_mode_detect"
                    : "message.gtalignment.probe_mode_reroute";
                player.displayClientMessage(Component.translatable(key), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            int mode = getMode(context.getItemInHand());
            if (mode == MODE_REROUTE) {
                DegradeManager.handleReroute(serverPlayer, serverLevel, context.getClickedPos());
            } else {
                DegradeManager.handleDetect(serverPlayer, serverLevel, context.getClickedPos());
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltipComponents,
        TooltipFlag isAdvanced
    ) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        int mode = getMode(stack);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GtaClientTooltips.appendFingerprintProbeTooltip(tooltipComponents, mode));
    }
}
