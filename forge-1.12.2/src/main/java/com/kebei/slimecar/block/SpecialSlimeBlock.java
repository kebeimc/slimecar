package com.kebei.slimecar.block;

import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.item.SpecialSlimeBlockItem;
import com.kebei.slimecar.part.PartType;
import net.minecraft.block.BlockSlime;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.block.SoundType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * 特殊的粘液块：可装载汽车零件，装载后依然像普通粘液块一样粘活塞。
 * 1.12.2 黏性通过覆写 Forge 的 isStickyBlock 实现（替代 1.20.1 的活塞 tag）。
 */
public class SpecialSlimeBlock extends BlockSlime {
    public static final PropertyEnum<PartType> PART = PropertyEnum.create("part", PartType.class);

    public SpecialSlimeBlock() {
        this.setHardness(0.4f);
        this.setSoundType(SoundType.SLIME);
        this.setLightOpacity(0);
        this.setDefaultState(this.blockState.getBaseState().withProperty(PART, PartType.NONE));
    }

    @Override
    public boolean isStickyBlock(IBlockState state) {
        return true;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, PART);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(PART, PartType.values()[meta]);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(PART).ordinal();
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        PartType part = SpecialSlimeBlockItem.getPart(stack);
        if (part != PartType.NONE) {
            world.setBlockState(pos, state.withProperty(PART, part), 3);
        }
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        drops.add(ModItems.specialSlimeWithPart(state.getValue(PART)));
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem(hand);
        PartType heldPart = PartType.ofItem(held.getItem());
        PartType current = state.getValue(PART);

        if (heldPart != PartType.NONE && current == PartType.NONE) {
            if (!world.isRemote) {
                world.setBlockState(pos, state.withProperty(PART, heldPart), 3);
                if (!player.capabilities.isCreativeMode) {
                    held.shrink(1);
                }
                player.sendStatusMessage(new TextComponentTranslation("slimecar.msg.installed", held.getDisplayName()), true);
            }
            return true;
        }

        if (heldPart == PartType.NONE && current != PartType.NONE && player.isSneaking()) {
            if (!world.isRemote) {
                world.setBlockState(pos, state.withProperty(PART, PartType.NONE), 3);
                spawnAsEntity(world, pos, new ItemStack(current.toItem()));
                player.sendStatusMessage(new TextComponentTranslation("slimecar.msg.removed",
                        new TextComponentTranslation(current.getTranslationKey())), true);
            }
            return true;
        }

        if (current != PartType.NONE && world.isRemote) {
            player.sendStatusMessage(new TextComponentTranslation("slimecar.tooltip.installed",
                    new TextComponentTranslation(current.getTranslationKey())), true);
        }

        return false;
    }
}
