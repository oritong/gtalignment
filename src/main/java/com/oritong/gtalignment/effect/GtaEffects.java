package com.oritong.gtalignment.effect;

import com.oritong.chocomocha_core.api.registry.ChocoRegistries;
import com.oritong.chocomocha_core.api.registry.ModRegistry;
import com.oritong.chocomocha_core.api.registry.RegistryEntry;
import com.oritong.gtalignment.GtAlignmentMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;

public final class GtaEffects {
    private static ModRegistry<MobEffect> effects;
    private static RegistryEntry<MobEffect> clearedBySafeguards;

    private GtaEffects() {
    }

    public static void register() {
        if (effects != null) {
            return;
        }
        effects = ChocoRegistries.of(Registries.MOB_EFFECT, GtAlignmentMod.MOD_ID);
        clearedBySafeguards = effects.register("cleared_by_safeguards", ClearedBySafeguardsEffect::new);
        effects.register();
    }

    public static MobEffect clearedBySafeguards() {
        if (clearedBySafeguards == null) {
            throw new IllegalStateException("GtaEffects has not been registered yet");
        }
        return clearedBySafeguards.get();
    }
}
