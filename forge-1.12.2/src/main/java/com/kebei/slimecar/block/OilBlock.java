package com.kebei.slimecar.block;

import com.kebei.slimecar.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.block.SoundType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 石油：地下稀有油藏。空铁桶右键装取 → 石油桶，石油桶右键车即可加油。
 */
public class OilBlock extends Block {
    public OilBlock() {
        super(Material.ROCK, MapColor.BLACK);
        this.setHardness(0.6f);
        this.setSoundType(SoundType.SLIME);
        this.setDefaultSlipperiness(0.8f);
        this.setLightOpacity(0);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem(hand);
        if (held.getItem() == Items.BUCKET) {
            if (!world.isRemote) {
                if (!player.capabilities.isCreativeMode) {
                    held.shrink(1);
                }
                ItemStack oil = new ItemStack(ModItems.OIL_BUCKET);
                if (!player.inventory.addItemStackToInventory(oil)) {
                    player.dropItem(oil, false);
                }
                world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
                world.playSound(null, pos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.PLAYERS, 1.0f, 0.9f);
            }
            return true;
        }
        return false;
    }
}
