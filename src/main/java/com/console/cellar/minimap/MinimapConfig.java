package com.console.cellar.minimap;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public class MinimapConfig {
    public static Configuration config;
    public static boolean showPlayers;
    public static boolean showMinimap;
    public static boolean showEnemies;
    public static int enemyRenderDistance;
    public static int configKeyCode;

    public static void init(File configFile) {
        config = new Configuration(configFile);
        config.load();
        MinimapConfig.syncConfig();
    }

    public static void syncConfig() {
        showPlayers = config.getBoolean("showPlayers", "General", true, "Render players on the minimap");
        showMinimap = config.getBoolean("showMinimap", "General", true, "Show/hide the minimap completely");
        showEnemies = config.getBoolean("showEnemies", "General", true, "Show/hide Mappet enemies on the minimap");
        enemyRenderDistance = config.getInt("enemyRenderDistance", "General", 64, 8, 256, "Distance in blocks at which enemies become visible on the minimap (8-256)");
        configKeyCode = config.getInt("KeyCode", "Controls", 26, 1, 255, "LWJGL KeyCode to open minimap configuration menu.");
        if (config.hasChanged()) {
            config.save();
        }
    }

    public static void togglePlayers() {
        showPlayers = !showPlayers;
        config.get("General", "showPlayers", true).set(showPlayers);
        config.save();
    }

    public static void toggleMinimap() {
        showMinimap = !showMinimap;
        config.get("General", "showMinimap", true).set(showMinimap);
        config.save();
    }

    public static void toggleEnemies() {
        showEnemies = !showEnemies;
        config.get("General", "showEnemies", true).set(showEnemies);
        config.save();
    }

    public static void increaseEnemyDistance() {
        enemyRenderDistance = Math.min(256, enemyRenderDistance + 8);
        config.get("General", "enemyRenderDistance", 64).set(enemyRenderDistance);
        config.save();
    }

    public static void decreaseEnemyDistance() {
        enemyRenderDistance = Math.max(8, enemyRenderDistance - 8);
        config.get("General", "enemyRenderDistance", 64).set(enemyRenderDistance);
        config.save();
    }

    public static String getDistanceText() {
        return "\u0420\u0430\u0434\u0438\u0443\u0441: " + enemyRenderDistance + " \u0431\u043b\u043e\u043a\u043e\u0432";
    }

    static {
        showPlayers = true;
        showMinimap = true;
        showEnemies = true;
        enemyRenderDistance = 64;
        configKeyCode = 26;
    }
}
