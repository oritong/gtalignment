package com.oritong.gtalignment.client;

import net.minecraft.client.Minecraft;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Set;

public final class ClientEnvironmentDetector {
    private static final Set<String> CHINA_ZONE_IDS = Set.of(
        "asia/shanghai",
        "asia/chongqing",
        "asia/harbin",
        "asia/urumqi",
        "prc"
    );
    private static final ZoneOffset UTC_PLUS_8 = ZoneOffset.ofHours(8);

    private ClientEnvironmentDetector() {
    }

    public static String currentLanguageCode() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null || mc.options.languageCode == null) {
            return "";
        }
        return mc.options.languageCode.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isZhCn() {
        return "zh_cn".equalsIgnoreCase(currentLanguageCode());
    }

    public static boolean isEnUs() {
        return "en_us".equalsIgnoreCase(currentLanguageCode());
    }

    public static boolean isUtcPlus8Timezone() {
        ZoneId zone = ZoneId.systemDefault();
        String id = zone.getId().toLowerCase(Locale.ROOT);
        if (CHINA_ZONE_IDS.contains(id)) {
            return true;
        }
        ZoneOffset standardOffset = zone.getRules().getStandardOffset(Instant.now());
        return UTC_PLUS_8.equals(standardOffset);
    }
}
