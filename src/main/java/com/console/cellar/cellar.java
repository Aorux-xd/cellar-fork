package com.console.cellar;

import com.console.cellar.config.CellarConfig;
import com.console.cellar.init.MainBlocks;
import com.console.cellar.minimap.MinimapConfig;
import com.console.cellar.proxy.CommonProxy;
import com.console.cellar.utils.handlers.LanFixHandler;
import com.console.cellar.utils.handlers.RoundStateHandler;
import java.io.File;
import neiron.worldlauncher.WorldLauncher;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;

@Mod(modid="cellar", name="Cellar", version="2.0", dependencies="required-after:mclib@[2.4.2,);")
public class cellar {
    @Mod.Instance
    public static cellar instance;
    public static final String MODID = "cellar";
    public static final String NAME = "Cellar";
    public static final String VERSION = "2.0";
    public static int ticksMusic;
    public static final String CLIENT = "com.console.cellar.proxy.ClientProxy";
    public static final String COMMON = "com.console.cellar.proxy.CommonProxy";
    @SidedProxy(clientSide="com.console.cellar.proxy.ClientProxy", serverSide="com.console.cellar.proxy.CommonProxy")
    public static CommonProxy proxy;
    public static CreativeTabs TabBlocks;
    public static CreativeTabs TabModels;

    public static final WorldLauncher worldLauncher = new WorldLauncher();
    public static final LanFixHandler lanFix = new LanFixHandler();
    public static final RoundStateHandler roundState = new RoundStateHandler();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.registerEventHandlers();
        proxy.preInit(event);
        lanFix.preInit(event);
        MinimapConfig.init(new File(event.getModConfigurationDirectory(), "minimap_cellar.cfg"));
        CellarConfig.init(new File(event.getModConfigurationDirectory(), "cellar.cfg"));
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        lanFix.init();
        roundState.init();
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        lanFix.onServerStarted(event);
    }

    static {
        ticksMusic = 0;
        TabBlocks = new CreativeTabs("blocks"){

            public ItemStack getTabIconItem() {
                return new ItemStack(MainBlocks.BRICKS);
            }
        };
        TabModels = new CreativeTabs("models"){

            public ItemStack getTabIconItem() {
                return new ItemStack(MainBlocks.TRASH1);
            }
        };
    }
}
