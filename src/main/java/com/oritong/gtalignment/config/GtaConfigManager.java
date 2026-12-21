package com.oritong.gtalignment.config;

import com.oritong.chocomocha_core.api.config.JsonConfig;
import com.oritong.chocomocha_core.api.platform.ChocoPlatform;
import com.oritong.gtalignment.GtAlignmentMod;

import java.nio.file.Path;
import java.util.function.Consumer;

public final class GtaConfigManager {
    private static JsonConfig<GtaConfig> config;

    private GtaConfigManager() {
    }

    public static synchronized void init() {
        if (config != null) {
            return;
        }
        Path path = ChocoPlatform.services().configDir().resolve(GtAlignmentMod.MOD_ID + ".json");
        config = new JsonConfig<>(path, GtaConfig.class, GtaConfig::new);
        config.load();
        config.get().sanitize();
        config.save();
    }

    public static JsonConfig<GtaConfig> holder() {
        if (config == null) {
            init();
        }
        return config;
    }

    public static GtaConfig get() {
        if (config == null) {
            init();
        }
        GtaConfig value = config.get();
        value.sanitize();
        return value;
    }

    public static GtaConfig update(Consumer<GtaConfig> editor) {
        if (config == null) {
            init();
        }
        return config.update(cfg -> {
            editor.accept(cfg);
            cfg.sanitize();
        });
    }
}
