package com.console.cellar.items;

import com.console.cellar.cellar;
import com.console.cellar.init.MainBlocks;
import com.console.cellar.utils.interfaces.IHasModel;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemBlock;

public class itemBlockStairs
extends BlockStairs
implements IHasModel {
    public itemBlockStairs(Block baseBlock, String name, CreativeTabs tab) {
        super(baseBlock.getDefaultState());
        this.setCreativeTab(tab);
        this.setRegistryName(name);
        this.setUnlocalizedName(name);
        this.useNeighborBrightness = true;
        MainBlocks.BLOCKS.add((Block)this);
    }

    @Override
    public void registerModels() {
        cellar.proxy.registerItemRenderer(ItemBlock.getItemFromBlock((Block)this), 0, "inventory");
    }
}

