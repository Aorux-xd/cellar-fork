package com.console.cellar.proxy;

import com.console.cellar.cellar;
import com.console.cellar.gui.SpectatorOverlay;
import com.console.cellar.minimap.MinimapKeyHandler;
import com.console.cellar.minimap.MinimapOverlay;
import com.console.cellar.utils.handlers.AddonManagerHandler;
import com.console.cellar.utils.handlers.EventHandler;
import com.console.cellar.utils.handlers.KeybindClear;
import com.console.cellar.utils.handlers.SpectatorKeyHandler;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class ClientProxy
extends CommonProxy {
    @Override
    public void registerItemRenderer(Item item, int meta, String id) {
        ModelLoader.setCustomModelResourceLocation((Item)item, (int)meta, (ModelResourceLocation)new ModelResourceLocation(item.getRegistryName(), id));
    }

    @Override
    public void registerBlockRenderer(ItemBlock itemBlock2, int meta, String id) {
        ModelLoader.setCustomModelResourceLocation((Item)itemBlock2, (int)meta, (ModelResourceLocation)new ModelResourceLocation(itemBlock2.getRegistryName(), id));
    }

    @Override
    public void registerEventHandlers() {
        MinecraftForge.EVENT_BUS.register((Object)new EventHandler());
        MinecraftForge.EVENT_BUS.register((Object)new AddonManagerHandler());
        MinecraftForge.EVENT_BUS.register((Object)new neiron.worldlauncher.event.EventHandler());
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        Minecraft.getMinecraft().gameSettings.guiScale = 2;
        Minecraft.getMinecraft().gameSettings.saveOptions();
        Minecraft.getMinecraft().gameSettings.loadOptions();
        cellar.worldLauncher.clientPreInit(event);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register((Object)new MinimapOverlay());
        MinecraftForge.EVENT_BUS.register((Object)new MinimapKeyHandler());
        MinecraftForge.EVENT_BUS.register((Object)new SpectatorOverlay());
        MinecraftForge.EVENT_BUS.register((Object)new SpectatorKeyHandler());
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        GameSettings settings = Minecraft.getMinecraft().gameSettings;
        List<KeyBinding> keybinds = Arrays.asList(settings.keyBindForward, settings.keyBindBack, settings.keyBindLeft, settings.keyBindRight, settings.keyBindSprint);
        KeybindClear.keepOnlyTheseKeyBindings(keybinds);
        neiron.worldlauncher.utils.Utils.initBlockbusterParticles();
    }
}
