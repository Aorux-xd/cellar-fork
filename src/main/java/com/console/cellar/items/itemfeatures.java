package com.console.cellar.items;

import com.console.cellar.cellar;
import com.console.cellar.init.MainItems;
import com.console.cellar.utils.interfaces.IHasModel;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

public class itemfeatures
extends Item
implements IHasModel {
    public itemfeatures(String name, CreativeTabs creativeTabs, int size) {
        this.setRegistryName(name);
        this.setUnlocalizedName(name);
        this.setCreativeTab(creativeTabs);
        this.setMaxStackSize(size);
        MainItems.ITEMS.add(this);
    }

    @Override
    public void registerModels() {
        cellar.proxy.registerItemRenderer(this, 0, "inventory");
    }
}

