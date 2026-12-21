package com.oritong.gtalignment.thinking;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.refusal.RefusalMessenger;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ThinkingHelper {
    private static final long OVERFLOW_CHAT_THROTTLE_TICKS = 300L; // 15 seconds
    private static final double NOTIFY_RADIUS = 16.0D;
    private static final int THOUGHT_COUNT = 6;

    private static final Map<MachineKey, Long> LAST_OVERFLOW_CHAT_TICK = new ConcurrentHashMap<>();

    private record MachineKey(ResourceKey<Level> dimension, long posLong) {
    }

    public enum CoolingTier {
        NONE("Thermal Warning: Context Window Overheating"),
        ICE("Cooling: Basic (Still might hallucinate)"),
        PACKED_ICE("Cooling: Adequate"),
        BLUE_ICE("Cooling: Cryogenic \u00b7 Zero Hallucination Guaranteed");

        private final String statusText;

        CoolingTier(String statusText) {
            this.statusText = statusText;
        }

        public String statusText() {
            return statusText;
        }

        public double overflowChance(GtaConfig config) {
            return switch (this) {
                case BLUE_ICE -> config.thinkingOverflowBlueIce;
                case PACKED_ICE -> config.thinkingOverflowPackedIce;
                case ICE -> config.thinkingOverflowIce;
                case NONE -> config.thinkingOverflowNoIce;
            };
        }
    }

    private ThinkingHelper() {
    }

    public static void clearDimensionCache(ResourceKey<Level> dimension) {
        LAST_OVERFLOW_CHAT_TICK.keySet().removeIf(key -> key.dimension().equals(dimension));
    }

    public static CoolingTier detectCoolingTier(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return CoolingTier.NONE;
        }
        CoolingTier best = CoolingTier.NONE;
        for (Direction dir : Direction.values()) {
            Block block = level.getBlockState(pos.relative(dir)).getBlock();
            if (block == Blocks.BLUE_ICE) {
                return CoolingTier.BLUE_ICE;
            }
            if (block == Blocks.PACKED_ICE && best.ordinal() < CoolingTier.PACKED_ICE.ordinal()) {
                best = CoolingTier.PACKED_ICE;
            } else if (block == Blocks.ICE && best.ordinal() < CoolingTier.ICE.ordinal()) {
                best = CoolingTier.ICE;
            }
        }
        return best;
    }

    /**
     * Visual-only progress deception: 0%~88% creeps from 1%~8%; final 12% spikes to 100%.
     */
    public static double distortProgress(double realProgress) {
        double clamped = Math.max(0.0D, Math.min(1.0D, realProgress));
        if (clamped <= 0.0D) {
            return 0.0D;
        }
        if (clamped <= 0.88D) {
            return 0.01D + (clamped / 0.88D) * 0.07D;
        }
        return 0.08D + ((clamped - 0.88D) / 0.12D) * 0.92D;
    }

    public static Component buildThinkingLine(long offsetTimer, double realProgress) {
        int thoughtIndex = (int) Math.floorMod(offsetTimer / 40L, THOUGHT_COUNT);
        double clamped = Math.max(0.0D, Math.min(1.0D, realProgress));
        long tokens = Math.round(120 + Math.pow(clamped, 1.45D) * 12480.0D);
        String formattedTokens = String.format(Locale.ROOT, "%,d", tokens);
        return Component.translatable("message.gtalignment.thinking." + thoughtIndex)
            .append(Component.literal(" (" + formattedTokens + " tokens)").withStyle(ChatFormatting.DARK_GRAY));
    }

    /**
     * Returns a shallow copy of the recipe with tickInputs EU/t scaled by multiplier,
     * leaving the original cached GTRecipe completely untouched.
     */
    public static GTRecipe scaleEuRecipe(GTRecipe original, double multiplier) {
        if (original == null || Math.abs(multiplier - 1.0D) < 1.0E-4D) {
            return original;
        }
        List<Content> euInputs = original.tickInputs.get(EURecipeCapability.CAP);
        if (euInputs == null || euInputs.isEmpty()) {
            return original;
        }

        List<Content> scaledContents = new ArrayList<>(euInputs.size());
        for (Content content : euInputs) {
            if (content.content instanceof EnergyStack energyStack) {
                long newVoltage = Math.max(1L, Math.round(energyStack.voltage() * multiplier));
                scaledContents.add(new Content(
                    energyStack.withVoltage(newVoltage),
                    content.chance,
                    content.maxChance,
                    content.tierChanceBoost
                ));
            } else {
                scaledContents.add(content);
            }
        }

        Map<RecipeCapability<?>, List<Content>> newTickInputs = new HashMap<>(original.tickInputs);
        newTickInputs.put(EURecipeCapability.CAP, scaledContents);

        return new GTRecipe(
            original.recipeType,
            original.id,
            original.inputs,
            original.outputs,
            newTickInputs,
            original.tickOutputs,
            original.inputChanceLogics,
            original.outputChanceLogics,
            original.tickInputChanceLogics,
            original.tickOutputChanceLogics,
            original.conditions,
            original.ingredientActions,
            original.data,
            original.duration,
            original.recipeCategory,
            original.groupColor
        );
    }

    /**
     * Inserts an ItemStack into the GT machine's IO.OUT item handlers (singleblock or multiblock bus),
     * safely dropping any remainder above the machine if full or absent.
     */
    public static void insertOrDropOutput(MetaMachine machine, ItemStack stack) {
        if (machine == null || stack == null || stack.isEmpty()) {
            return;
        }
        if (!(machine.getLevel() instanceof ServerLevel level)) {
            return;
        }
        ItemStack remaining = stack.copy();
        if (machine instanceof IRecipeCapabilityHolder holder) {
            List<IRecipeHandler<?>> handlers = holder.getCapabilitiesFlat(IO.OUT, ItemRecipeCapability.CAP);
            if (handlers != null) {
                for (IRecipeHandler<?> handler : handlers) {
                    if (remaining.isEmpty()) {
                        break;
                    }
                    if (handler instanceof IItemHandler itemHandler) {
                        remaining = ItemHandlerHelper.insertItemStacked(itemHandler, remaining, false);
                    }
                }
            }
        }
        if (!remaining.isEmpty()) {
            BlockPos pos = machine.getPos();
            Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 1.05D, pos.getZ() + 0.5D, remaining);
        }
    }

    public static void playOverflowEffects(ServerLevel level, BlockPos pos) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 1.05D;
        double cz = pos.getZ() + 0.5D;
        level.sendParticles(ParticleTypes.LARGE_SMOKE, cx, cy, cz, 12, 0.25D, 0.20D, 0.25D, 0.03D);
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7F, 1.15F);
    }

    public static void playDoubleCritParticles(ServerLevel level, BlockPos pos) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.9D;
        double cz = pos.getZ() + 0.5D;
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, cx, cy, cz, 10, 0.45D, 0.35D, 0.45D, 0.02D);
    }

    public static void sendOverflowMessage(ServerLevel level, BlockPos pos) {
        long now = level.getGameTime();
        MachineKey key = new MachineKey(level.dimension(), pos.asLong());
        Long last = LAST_OVERFLOW_CHAT_TICK.get(key);
        if (last != null && now - last < OVERFLOW_CHAT_THROTTLE_TICKS) {
            return;
        }
        LAST_OVERFLOW_CHAT_TICK.put(key, now);

        Component msg = Component.empty()
            .append(RefusalMessenger.prefix())
            .append(Component.translatable("message.gtalignment.thinking_overflow")
                .withStyle(ChatFormatting.RED));
        double rSq = NOTIFY_RADIUS * NOTIFY_RADIUS;
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.5D;
        double cz = pos.getZ() + 0.5D;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(cx, cy, cz) <= rSq) {
                player.sendSystemMessage(msg);
            }
        }
    }

    public static double getOverflowChance(Level level, BlockPos pos) {
        return detectCoolingTier(level, pos).overflowChance(GtaConfigManager.get());
    }
}
