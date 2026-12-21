package com.oritong.gtalignment.cover;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.minecraft.core.Direction;

/**
 * Extended Thinking Mode cover: boosts EU/t and quota drain while stalling visible progress
 * until 88%, then either doubles output (35%) or overheats into Hallucination Ash without cooling.
 */
public final class ExtendedThinkingCover extends CoverBehavior {
    private static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
        ExtendedThinkingCover.class,
        CoverBehavior.MANAGED_FIELD_HOLDER
    );

    public ExtendedThinkingCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide) {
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

    public static boolean hasExtendedThinkingCover(MetaMachine machine) {
        if (machine == null || machine.getCoverContainer() == null) {
            return false;
        }
        for (CoverBehavior cover : machine.getCoverContainer().getCovers()) {
            if (cover instanceof ExtendedThinkingCover) {
                return true;
            }
        }
        return false;
    }
}
