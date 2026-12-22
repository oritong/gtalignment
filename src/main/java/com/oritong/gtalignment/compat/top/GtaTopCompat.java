package com.oritong.gtalignment.compat.top;

import com.oritong.chocomocha_core.api.platform.ChocoPlatform;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.config.GtaConfigManager;
import com.oritong.gtalignment.senate.HatchStatusHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.InterModComms;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.function.Function;

/**
 * Zero-dependency TheOneProbe integration via IMC and dynamic proxy.
 */
public final class GtaTopCompat {
    private static final ResourceLocation PROVIDER_ID = new ResourceLocation(GtAlignmentMod.MOD_ID, "hatch_status");

    private GtaTopCompat() {
    }

    public static void registerIfLoaded() {
        if (!ChocoPlatform.services().isModLoaded("theoneprobe")) {
            return;
        }
        InterModComms.sendTo("theoneprobe", "getTheOneProbe", () -> (Function<Object, Void>) probe -> {
            registerProvider(probe);
            return null;
        });
    }

    private static void registerProvider(Object probe) {
        try {
            ClassLoader loader = probe.getClass().getClassLoader();
            Class<?> providerIface = Class.forName("mcjty.theoneprobe.api.IProbeInfoProvider", false, loader);

            Object provider = Proxy.newProxyInstance(loader, new Class<?>[]{providerIface}, (proxy, method, args) -> {
                String name = method.getName();
                if ("getID".equals(name)) {
                    return PROVIDER_ID;
                }
                if ("addProbeInfo".equals(name) && args != null && args.length >= 6) {
                    if (!HatchStatusHelper.shouldShowInTooltipMod(GtaConfigManager.get())) {
                        return null;
                    }
                    Object probeInfo = args[1];
                    Level level = (Level) args[2];
                    Object hitData = args[5];
                    Method getPos = hitData.getClass().getMethod("getPos");
                    BlockPos pos = (BlockPos) getPos.invoke(hitData);
                    List<HatchStatusHelper.StatusLine> lines = HatchStatusHelper.buildStatusLines(level, pos);
                    if (!lines.isEmpty()) {
                        Method textMethod = probeInfo.getClass().getMethod("text", Component.class);
                        for (HatchStatusHelper.StatusLine line : lines) {
                            textMethod.invoke(probeInfo, line.component());
                        }
                    }
                    return null;
                }
                return switch (name) {
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> args != null && args.length == 1 && proxy == args[0];
                    case "toString" -> "GtaTopHatchStatusProvider";
                    default -> null;
                };
            });

            Method registerMethod = probe.getClass().getMethod("registerProvider", providerIface);
            registerMethod.invoke(probe, provider);
            GtAlignmentMod.LOGGER.info("Registered TheOneProbe hatch status provider.");
        } catch (Throwable ex) {
            GtAlignmentMod.LOGGER.warn("Failed to register TheOneProbe integration: {}", ex.getMessage());
        }
    }
}
