package com.console.cellar.items;

import com.console.cellar.cellar;
import com.console.cellar.init.MainBlocks;
import com.console.cellar.utils.interfaces.IHasModel;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemBlock;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class itemBlockTick
extends Block
implements IHasModel {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    protected AxisAlignedBB baseBoundingBox = FULL_BLOCK_AABB;
    protected boolean isCollisionEnabled = true;
    protected boolean isRotationEnabled = true;
    protected String transparency = "SOLID";
    protected List<AxisAlignedBB> multiboxes = new ArrayList<AxisAlignedBB>();
    private ItemBlock item;
    protected String pathNode = "BLOCKED";

    public itemBlockTick(String name, Material material, CreativeTabs creativeTabs, SoundType soundType) {
        super(material);
        this.setRegistryName(name);
        this.setUnlocalizedName(name);
        this.setCreativeTab(creativeTabs);
        this.setSoundType(soundType);
        this.setHardness(3.0f);
        this.setResistance(3.0f);
        this.setDefaultState(this.blockState.getBaseState().withProperty((IProperty)FACING, (Comparable)EnumFacing.NORTH));
        MainBlocks.BLOCKS.add(this);
    }

    public itemBlockTick setTransparency(String type) {
        this.transparency = type;
        return this;
    }

    public itemBlockTick addHitbox(AxisAlignedBB hitbox) {
        this.multiboxes.add(hitbox);
        return this;
    }

    public itemBlockTick setLightValue(int level) {
        this.setLightLevel((float)level / 15.0f);
        return this;
    }

    public itemBlockTick setAIPathNode(String pathNode) {
        this.pathNode = pathNode;
        return this;
    }

    public itemBlockTick setBoundingBox(AxisAlignedBB bb) {
        this.baseBoundingBox = bb;
        return this;
    }

    public itemBlockTick setCollisionEnabled(boolean enabled) {
        this.isCollisionEnabled = enabled;
        return this;
    }

    public PathNodeType getAiPathNodeType(IBlockState state, IBlockAccess world, BlockPos pos) {
        switch (this.pathNode.toUpperCase()) {
            case "BLOCKED": {
                return PathNodeType.BLOCKED;
            }
            case "WALKABLE": {
                return PathNodeType.WALKABLE;
            }
        }
        return PathNodeType.BLOCKED;
    }

    public itemBlockTick setRotationEnabled(boolean enabled) {
        this.isRotationEnabled = enabled;
        return this;
    }

    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        if (!this.isRotationEnabled) {
            return this.baseBoundingBox;
        }
        EnumFacing facing = (EnumFacing)state.getValue((IProperty)FACING);
        switch (facing) {
            case SOUTH: {
                return new AxisAlignedBB(1.0 - this.baseBoundingBox.maxX, this.baseBoundingBox.minY, 1.0 - this.baseBoundingBox.maxZ, 1.0 - this.baseBoundingBox.minX, this.baseBoundingBox.maxY, 1.0 - this.baseBoundingBox.minZ);
            }
            case WEST: {
                return new AxisAlignedBB(this.baseBoundingBox.minZ, this.baseBoundingBox.minY, 1.0 - this.baseBoundingBox.maxX, this.baseBoundingBox.maxZ, this.baseBoundingBox.maxY, 1.0 - this.baseBoundingBox.minX);
            }
            case EAST: {
                return new AxisAlignedBB(1.0 - this.baseBoundingBox.maxZ, this.baseBoundingBox.minY, this.baseBoundingBox.minX, 1.0 - this.baseBoundingBox.minZ, this.baseBoundingBox.maxY, this.baseBoundingBox.maxX);
            }
        }
        return this.baseBoundingBox;
    }

    public void addCollisionBoxToList(IBlockState blockstate, World world, BlockPos pos, AxisAlignedBB baseBoundingBox, List<AxisAlignedBB> boxes, @Nullable Entity entity, boolean p_185477_7_) {
        EnumFacing facing = (EnumFacing)blockstate.getValue((IProperty)FACING);
        if (!this.multiboxes.isEmpty()) {
            Iterator<AxisAlignedBB> iterator = this.multiboxes.iterator();
            while (iterator.hasNext()) {
                AxisAlignedBB hitbox;
                AxisAlignedBB rotatedBox = hitbox = iterator.next();
                switch (facing) {
                    case SOUTH: {
                        rotatedBox = new AxisAlignedBB(1.0 - hitbox.maxX, hitbox.minY, 1.0 - hitbox.maxZ, 1.0 - hitbox.minX, hitbox.maxY, 1.0 - hitbox.minZ);
                        break;
                    }
                    case WEST: {
                        rotatedBox = new AxisAlignedBB(hitbox.minZ, hitbox.minY, 1.0 - hitbox.maxX, hitbox.maxZ, hitbox.maxY, 1.0 - hitbox.minX);
                        break;
                    }
                    case EAST: {
                        rotatedBox = new AxisAlignedBB(1.0 - hitbox.maxZ, hitbox.minY, hitbox.minX, 1.0 - hitbox.minZ, hitbox.maxY, hitbox.maxX);
                        break;
                    }
                    default: {
                        rotatedBox = hitbox;
                    }
                }
                itemBlockTick.addCollisionBoxToList((BlockPos)pos, (AxisAlignedBB)baseBoundingBox, boxes, (AxisAlignedBB)rotatedBox);
            }
        } else if (this.isCollisionEnabled) {
            AxisAlignedBB rotatedBox = this.baseBoundingBox;
            switch (facing) {
                case SOUTH: {
                    rotatedBox = new AxisAlignedBB(1.0 - this.baseBoundingBox.maxX, this.baseBoundingBox.minY, 1.0 - this.baseBoundingBox.maxZ, 1.0 - this.baseBoundingBox.minX, this.baseBoundingBox.maxY, 1.0 - this.baseBoundingBox.minZ);
                    break;
                }
                case WEST: {
                    rotatedBox = new AxisAlignedBB(this.baseBoundingBox.minZ, this.baseBoundingBox.minY, 1.0 - this.baseBoundingBox.maxX, this.baseBoundingBox.maxZ, this.baseBoundingBox.maxY, 1.0 - this.baseBoundingBox.minX);
                    break;
                }
                case EAST: {
                    rotatedBox = new AxisAlignedBB(1.0 - this.baseBoundingBox.maxZ, this.baseBoundingBox.minY, this.baseBoundingBox.minX, 1.0 - this.baseBoundingBox.minZ, this.baseBoundingBox.maxY, this.baseBoundingBox.maxX);
                    break;
                }
                default: {
                    rotatedBox = this.baseBoundingBox;
                }
            }
            itemBlockTick.addCollisionBoxToList((BlockPos)pos, (AxisAlignedBB)baseBoundingBox, boxes, (AxisAlignedBB)rotatedBox);
        }
    }

    public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos) {
        return this.isCollisionEnabled ? this.getBoundingBox(blockState, worldIn, pos) : NULL_AABB;
    }

    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        if (this.isRotationEnabled) {
            return this.getDefaultState().withProperty((IProperty)FACING, (Comparable)placer.getHorizontalFacing().getOpposite());
        }
        return this.getDefaultState();
    }

    @SideOnly(value=Side.CLIENT)
    public BlockRenderLayer getBlockLayer() {
        switch (this.transparency) {
            case "CUTOUT": {
                return BlockRenderLayer.CUTOUT;
            }
            case "CUTOUT_MIPPED": {
                return BlockRenderLayer.CUTOUT_MIPPED;
            }
            case "TRANSLUCENT": {
                return BlockRenderLayer.TRANSLUCENT;
            }
        }
        return BlockRenderLayer.SOLID;
    }

    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer((Block)this, new IProperty[]{FACING});
    }

    public int getMetaFromState(IBlockState state) {
        return ((EnumFacing)state.getValue((IProperty)FACING)).getHorizontalIndex();
    }

    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty((IProperty)FACING, (Comparable)EnumFacing.getHorizontal((int)meta));
    }

    public void onBlockAdded(World world, BlockPos pos, IBlockState state) {
    }

    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public void registerModels() {
        cellar.proxy.registerItemRenderer(ItemBlock.getItemFromBlock((Block)this), 0, "inventory");
    }
}

