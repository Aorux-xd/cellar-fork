package com.console.cellar.utils.handlers;

import com.console.cellar.init.MainBlocks;
import com.console.cellar.init.MainItems;
import com.console.cellar.utils.interfaces.IHasModel;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistryEntry;

@Mod.EventBusSubscriber
public class RegisterHandler {
    static SoundEvent[] soundEvents = new SoundEvent[]{(SoundEvent)new SoundEvent(new ResourceLocation("cellar", "button")).setRegistryName("button"), (SoundEvent)new SoundEvent(new ResourceLocation("cellar", "ost_youlldie")).setRegistryName("ost_youlldie"), (SoundEvent)new SoundEvent(new ResourceLocation("cellar", "ost_memory")).setRegistryName("ost_memory"), (SoundEvent)new SoundEvent(new ResourceLocation("cellar", "ost_maintheme")).setRegistryName("ost_maintheme"), (SoundEvent)new SoundEvent(new ResourceLocation("cellar", "ost_killyousoon")).setRegistryName("ost_killyousoon"), (SoundEvent)new SoundEvent(new ResourceLocation("cellar", "ost_comecloser")).setRegistryName("ost_comecloser")};

    @SubscribeEvent
    public static void OnItemRegister(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(MainItems.ITEMS.toArray(new Item[0]));
        for (Block block : MainBlocks.BLOCKS) {
            if (block.getRegistryName() == null) continue;
            ItemBlock itemBlock2 = new ItemBlock(block);
            itemBlock2.setRegistryName(block.getRegistryName());
            event.getRegistry().register(itemBlock2);
        }
    }

    @SubscribeEvent
    public static void onBlockRegister(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(MainBlocks.BLOCKS.toArray(new Block[0]));
    }

    @SubscribeEvent
    public static void onModelRegister(ModelRegistryEvent event) {
        for (Item item : MainItems.ITEMS) {
            if (!(item instanceof IHasModel)) continue;
            ((IHasModel)item).registerModels();
        }
        for (Block block : MainBlocks.BLOCKS) {
            if (!(block instanceof IHasModel)) continue;
            ((IHasModel)block).registerModels();
        }
    }

    @SubscribeEvent
    public static void onSoundRegister(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().registerAll(soundEvents);
    }
}

