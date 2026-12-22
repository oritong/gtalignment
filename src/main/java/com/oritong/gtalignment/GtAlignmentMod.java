package com.oritong.gtalignment;

import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.mojang.logging.LogUtils;
import com.oritong.chocomocha_core.api.client.ChocoConfigScreens;
import com.oritong.chocomocha_core.api.network.ChocoNetwork;
import com.oritong.chocomocha_core.api.network.NetworkChannel;
import com.oritong.chocomocha_core.platform.forge.ForgeCoreBootstrap;
import com.oritong.gtalignment.compat.top.GtaTopCompat;
import com.oritong.gtalignment.config.GtaConfig;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.cover.GtaCovers;
import com.oritong.gtalignment.effect.GtaEffects;
import com.oritong.gtalignment.item.GtaItems;
import com.oritong.gtalignment.network.GtaNetwork;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(GtAlignmentMod.MOD_ID)
public final class GtAlignmentMod {
    public static final String MOD_ID = "gtalignment";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static NetworkChannel networkChannel;

    public GtAlignmentMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeCoreBootstrap.registerMod(MOD_ID, modBus);

        GtaConfigManager.init();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ChocoConfigScreens.registerJsonConfig(
            MOD_ID,
            GtaConfigManager.holder(),
            Component.translatable("itemGroup.gtalignment"),
            () -> GtaConfigManager.holder().get().sanitize(),
            GtaConfig::new
        ));
        GtaEffects.register();
        GtaItems.register(modBus);
        modBus.addGenericListener(CoverDefinition.class, GtaCovers::register);
        modBus.addListener((InterModEnqueueEvent event) -> GtaTopCompat.registerIfLoaded());

        networkChannel = ChocoNetwork.createChannel(MOD_ID, "main", "1");
        GtaNetwork.registerPackets(networkChannel);

        LOGGER.info("GregTech: Alignment initialized.");
    }

    public static NetworkChannel network() {
        if (networkChannel == null) {
            throw new IllegalStateException("GtAlignmentMod network channel has not been initialized yet");
        }
        return networkChannel;
    }
}
