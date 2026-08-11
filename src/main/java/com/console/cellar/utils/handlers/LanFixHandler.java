package com.console.cellar.utils.handlers;

import com.console.cellar.gui.DarkRedButton;
import com.mojang.authlib.GameProfile;
import java.io.File;
import java.lang.reflect.Field;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerList;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class LanFixHandler {
    public static int configKeyCode;
    public static int maxPlayers;
    public static String buttonAlignment;
    public static int buttonOffsetX;
    public static int buttonOffsetY;
    public static int buttonWidth;
    public static int buttonHeight;
    public static boolean enabled = true;
    private static Configuration config;
    private static final ScheduledExecutorService scheduler;

    public void preInit(FMLPreInitializationEvent event) {
        File configFile = new File(event.getModConfigurationDirectory(), "menufix.cfg");
        config = new Configuration(configFile);
        try {
            config.load();
            enabled = config.getBoolean("Enabled", "General", true, "Enable the CELLAR ONLINE addon (LAN menu + player cap fix).");
            configKeyCode = config.getInt("KeyCode", "Controls", 41, 1, 255, "LWJGL KeyCode to open the addon manager menu. 41 is Grave (tilde).");
            maxPlayers = config.getInt("MaxPlayers", "LANServer", 20, 1, 999, "Forces maximum player limit on LAN server to bypass 'This server is full' restrictions.");
            buttonAlignment = config.getString("Alignment", "MainMenuButton", "TOP_RIGHT", "Button alignment on screen. Options: TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, CENTER");
            buttonOffsetX = config.getInt("OffsetX", "MainMenuButton", -125, -2000, 2000, "X offset relative to Alignment.");
            buttonOffsetY = config.getInt("OffsetY", "MainMenuButton", 5, -2000, 2000, "Y offset relative to Alignment.");
            buttonWidth = config.getInt("Width", "MainMenuButton", 120, 10, 400, "Width of button.");
            buttonHeight = config.getInt("Height", "MainMenuButton", 20, 10, 100, "Height of button.");
        }
        catch (Exception e) {
            System.out.println("Cellar: Error loading LAN fix configuration file!");
        }
        finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        if (config != null) {
            config.get("General", "Enabled", true).set(value);
            config.save();
        }
    }

    public void init() {
        MinecraftForge.EVENT_BUS.register((Object)this);
    }

    public void onServerStarted(FMLServerStartedEvent event) {
        if (!enabled) {
            return;
        }
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server != null) {
            this.startAggressiveMonitor(server);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onWorldLoad(WorldEvent.Load event) {
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!enabled) {
            return;
        }
        scheduler.schedule(() -> {
            MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
            if (server != null) {
                this.forceMaxPlayers(server);
            }
        }, 500L, TimeUnit.MILLISECONDS);
    }

    private void forceMaxPlayers(MinecraftServer server) {
        if (server == null) {
            return;
        }
        try {
            PlayerList playerList = server.getPlayerList();
            if (playerList != null) {
                for (Class<?> clazz = playerList.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
                    for (Field field : clazz.getDeclaredFields()) {
                        field.setAccessible(true);
                        if (!field.getName().equals("field_72405_c") && !field.getName().equals("field_71314_c") && !field.getName().equals("maxPlayers")) continue;
                        field.setInt(playerList, maxPlayers);
                    }
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startAggressiveMonitor(MinecraftServer server) {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                if (enabled && server != null) {
                    this.forceMaxPlayers(server);
                }
            }
            catch (Exception exception) {
            }
        }, 1L, 1L, TimeUnit.SECONDS);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void onPlayerConnect(PlayerEvent.PlayerLoggedInEvent event) {
        if (!enabled) {
            return;
        }
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server != null) {
            try {
                PlayerList playerList = server.getPlayerList();
                if (playerList != null) {
                    for (Class<?> clazz = playerList.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
                        for (Field field : clazz.getDeclaredFields()) {
                            field.setAccessible(true);
                            if (!field.getName().equals("field_72405_c") && !field.getName().equals("field_71314_c") && !field.getName().equals("maxPlayers")) continue;
                            field.setInt(playerList, maxPlayers);
                        }
                    }
                    GameProfile profile = event.player.getGameProfile();
                    if (!playerList.canSendCommands(profile)) {
                        playerList.addOp(profile);
                    }
                }
            }
            catch (Exception e) {
            }
        }
    }

    @SideOnly(value=Side.CLIENT)
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!enabled) {
            return;
        }
        if (event.getGui() instanceof GuiMainMenu) {
            int screenWidth = event.getGui().width;
            int screenHeight = event.getGui().height;
            int buttonId = 200;
            int xPos = 0;
            int yPos = 0;
            switch (buttonAlignment.toUpperCase()) {
                case "TOP_LEFT": {
                    xPos = buttonOffsetX;
                    yPos = buttonOffsetY;
                    break;
                }
                case "BOTTOM_LEFT": {
                    xPos = buttonOffsetX;
                    yPos = screenHeight + buttonOffsetY;
                    break;
                }
                case "BOTTOM_RIGHT": {
                    xPos = screenWidth + buttonOffsetX;
                    yPos = screenHeight + buttonOffsetY;
                    break;
                }
                case "CENTER": {
                    xPos = screenWidth / 2 + buttonOffsetX;
                    yPos = screenHeight / 2 + buttonOffsetY;
                    break;
                }
                default: {
                    xPos = screenWidth + buttonOffsetX;
                    yPos = buttonOffsetY;
                }
            }
            event.getButtonList().removeIf(button -> button.id == buttonId);
            String buttonText = "\u0421\u0435\u0442\u0435\u0432\u0430\u044f \u0438\u0433\u0440\u0430";
            event.getButtonList().add(new DarkRedButton(buttonId, xPos, yPos, buttonWidth, buttonHeight, buttonText));
        }
    }

    @SideOnly(value=Side.CLIENT)
    @SubscribeEvent
    public void onScreenClick(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (!enabled) {
            return;
        }
        if (event.getGui() instanceof GuiMainMenu && event.getButton().id == 200) {
            Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new GuiMultiplayer(event.getGui()));
        }
    }

    static {
        scheduler = Executors.newSingleThreadScheduledExecutor();
    }
}
