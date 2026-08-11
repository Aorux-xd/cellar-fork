package com.console.cellar.config;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public class CellarConfig {
    public static Configuration config;
    public static boolean batteriesMultiplier;

    public static void init(File configFile) {
        config = new Configuration(configFile);
        syncConfig();
    }

    public static void syncConfig() {
        config.load();
        batteriesMultiplier = config.getBoolean("batteries", "General", false, "If true, the number of batteries (fuses) spawned on the map scales with the number of players currently online. If false, the map spawns a single battery at a time, same as before.");
        if (config.hasChanged()) {
            config.save();
        }
    }

    public static int getBatteryMultiplier(int playerCount) {
        if (!batteriesMultiplier) {
            return 1;
        }
        if (playerCount < 1) {
            return 1;
        }
        if (playerCount >= 10) {
            return playerCount / 2;
        }
        return playerCount;
    }
}
