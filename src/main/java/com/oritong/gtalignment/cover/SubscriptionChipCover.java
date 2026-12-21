package com.oritong.gtalignment.cover;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.oritong.gtalignment.quota.PlayerQuotaData;
import com.oritong.gtalignment.quota.QuotaManager;
import com.oritong.gtalignment.quota.SubscriptionTier;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * Subscription chip cover providing quota drain reduction based on chip tier:
 * PRO (-50%), MAX_5X (-80%), MAX_20X (-100% exempt).
 */
public final class SubscriptionChipCover extends CoverBehavior {
    private static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
        SubscriptionChipCover.class,
        CoverBehavior.MANAGED_FIELD_HOLDER
    );

    private final SubscriptionTier tier;

    @Persisted
    private String ownerUuid = "";

    public SubscriptionChipCover(
        CoverDefinition definition,
        ICoverable coverHolder,
        Direction attachedSide,
        SubscriptionTier tier
    ) {
        super(definition, coverHolder, attachedSide);
        this.tier = tier;
    }

    public SubscriptionTier tier() {
        return tier;
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public boolean canAttach() {
        return MetaMachine.getMachine(coverHolder.getLevel(), coverHolder.getPos()) != null;
    }

    @Override
    public void onAttached(ItemStack itemStack, ServerPlayer player) {
        super.onAttached(itemStack, player);
        if (!coverHolder.isRemote() && player != null) {
            ownerUuid = player.getUUID().toString();
            QuotaManager.recordMachineOwner(coverHolder.getLevel(), coverHolder.getPos(), player.getUUID());
            onChanged();
            coverHolder.markDirty();

            boolean held = tier.requiresAntiFraudCheck() && QuotaManager.checkTierAntiCarding(player, tier);
            if (!held) {
                String key = switch (tier) {
                    case PRO -> "message.gtalignment.pro_attached";
                    case MAX_5X -> "message.gtalignment.max5x_attached";
                    case MAX_20X -> "message.gtalignment.max20x_attached";
                    default -> "message.gtalignment.pro_attached";
                };
                player.sendSystemMessage(Component.empty()
                    .append(RefusalMessenger.prefix())
                    .append(Component.translatable(key).withStyle(ChatFormatting.GOLD)));
            }
        }
    }

    public boolean isActive(MetaMachine machine) {
        if (!tier.requiresAntiFraudCheck()) {
            return true;
        }
        if (ownerUuid.isEmpty() || !(machine.getLevel() instanceof ServerLevel serverLevel)) {
            return true;
        }
        try {
            UUID uuid = UUID.fromString(ownerUuid);
            ServerPlayer owner = serverLevel.getServer().getPlayerList().getPlayer(uuid);
            if (owner != null) {
                return !PlayerQuotaData.isMax20xBillingHold(owner);
            }
        } catch (IllegalArgumentException ignored) {
        }
        return true;
    }

    /**
     * Returns the lowest quota drain multiplier across all active subscription chip covers on a machine.
     * 1.0 = no cover reduction, 0.50 = PRO (-50%), 0.20 = MAX_5X (-80%), 0.0 = MAX_20X (-100% exempt).
     */
    public static double getLowestDrainMultiplier(MetaMachine machine) {
        double best = 1.0D;
        if (machine == null || machine.getCoverContainer() == null) {
            return best;
        }
        for (CoverBehavior cover : machine.getCoverContainer().getCovers()) {
            if (cover instanceof SubscriptionChipCover chipCover && chipCover.isActive(machine)) {
                best = Math.min(best, chipCover.tier().coverDrainMultiplier());
            }
        }
        return best;
    }
}
