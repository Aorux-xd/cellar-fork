package com.console.cellar.items;

import com.console.cellar.cellar;
import com.console.cellar.init.MainBlocks;
import com.console.cellar.utils.interfaces.IHasModel;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemBlock;

public class itemFullBlock
extends Block
implements IHasModel {
    public itemFullBlock(String name, Material material, CreativeTabs creativeTabs, SoundType soundType) {
        super(material);
        this.setRegistryName(name);
        this.setUnlocalizedName(name);
        this.setCreativeTab(creativeTabs);
        this.setSoundType(soundType);
        this.setHardness(3.0f);
        this.setResistance(3.0f);
        MainBlocks.BLOCKS.add(this);
    }

    @Override
    public void registerModels() {
        cellar.proxy.registerItemRenderer(ItemBlock.getItemFromBlock((Block)this), 0, "inventory");
    }
}

