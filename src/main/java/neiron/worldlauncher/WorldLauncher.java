package neiron.worldlauncher;

import java.io.File;
import mchorse.mclib.McLib;
import mchorse.mclib.config.ConfigBuilder;
import mchorse.mclib.config.ConfigManager;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.config.values.ValueString;
import mchorse.mclib.events.RegisterConfigEvent;
import neiron.worldlauncher.discordRPC.DiscordRPC;
import neiron.worldlauncher.utils.ValueUpdateButton;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class WorldLauncher {
    public static final String MODID = "worldlauncher";
    private static boolean runningRPC = true;
    public static ConfigManager configs;
    public static ValueBoolean customMap;
    public static ValueBoolean load;
    public static ValueString mapId;
    public static ValueBoolean customPauseMenu;
    public static ValueString scriptName;
    public static ValueString windowName;
    public static ValueBoolean customIcon;
    public static ValueString pathIcon;
    public static ValueString pathIcon32;
    public static ValueBoolean hidespectators;

    @SubscribeEvent
    public void onConfigRegister(RegisterConfigEvent event) {
        ConfigBuilder builder = event.createBuilder(MODID);
        customMap = (ValueBoolean)builder.category("custom_map").getBoolean("custom_map", false).clientSide();
        builder.getCategory().markClientSide();
        mapId = builder.category("map").getString("map_id", "");
        builder.getCategory().markClientSide();
        load = (ValueBoolean)builder.category("load").getBoolean("load", false).clientSide();
        builder.getCategory().markClientSide();
        customPauseMenu = (ValueBoolean)builder.category("pause_menu").getBoolean("has_custom_menu", false).clientSide();
        builder.getCategory().markClientSide();
        scriptName = builder.category("script_name").getString("script_name", "");
        builder.getCategory().markClientSide();
        windowName = builder.category("window_name").getString("window_name", "CELLAR Fork by HELOUNN");
        builder.getCategory().markClientSide();
        customIcon = (ValueBoolean)builder.category("custom_icon").getBoolean("custom_icon", false).clientSide();
        builder.getCategory().markClientSide();
        pathIcon = builder.category("path").getString("path", "");
        builder.getCategory().markClientSide();
        pathIcon32 = builder.category("path32").getString("path32", "");
        builder.getCategory().markClientSide();
        hidespectators = (ValueBoolean)builder.category("hidespectators").getBoolean("hidespectators", false).clientSide();
        builder.getCategory().markClientSide();
        builder.category("button_update").register(new ValueUpdateButton("button_update").clientSide());
        builder.getCategory().markClientSide();
    }

    public void clientPreInit(FMLPreInitializationEvent event) {
        McLib.EVENT_BUS.register((Object)this);
        configs = new ConfigManager();
        File configFolder = Loader.instance().getConfigDir();
        configFolder.mkdir();
        configs.register(configFolder);
        DiscordRPC.init();
        Thread rpcThread = new Thread(() -> {
            while (runningRPC) {
                DiscordRPC.updateRPC();
                try {
                    Thread.sleep(100L);
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "RPC-Callback-Handler");
        rpcThread.setDaemon(true);
        rpcThread.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            runningRPC = false;
            try {
                rpcThread.join(2000L);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Shutdown-DiscordRPC-Handler"));
        ValueUpdateButton.update();
    }
}
