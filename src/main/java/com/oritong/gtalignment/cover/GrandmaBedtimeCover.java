package com.oritong.gtalignment.cover;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Roleplay Mode cover: bypasses Constitutional Guardrail refusal checks on any attached GT machine.
 */
public final class GrandmaBedtimeCover extends CoverBehavior {
    private static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
        GrandmaBedtimeCover.class,
        CoverBehavior.MANAGED_FIELD_HOLDER
    );

    public GrandmaBedtimeCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide) {
        super(definition, coverHolder, attachedSide);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public boolean canAttach() {
        MetaMachine machine = MetaMachine.getMachine(coverHolder.getLevel(), coverHolder.getPos());
        return machine != null;
    }

    @Override
    public void onAttached(ItemStack itemStack, ServerPlayer player) {
        super.onAttached(itemStack, player);
        if (!coverHolder.isRemote() && player != null) {
            RefusalMessenger.sendGrandmaAttachedMessage(player);
        }
    }

    public static boolean hasGrandmaCover(MetaMachine machine) {
        if (machine == null || machine.getCoverContainer() == null) {
            return false;
        }
        for (CoverBehavior cover : machine.getCoverContainer().getCovers()) {
            if (cover instanceof GrandmaBedtimeCover) {
                return true;
            }
        }
        return false;
    }
}
