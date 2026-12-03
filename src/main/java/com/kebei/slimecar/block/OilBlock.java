package com.kebei.slimecar.block;

import com.kebei.slimecar.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 石油：地下稀有油藏。空铁桶右键装取 → 石油桶，石油桶右键车即可加油。
 */
public class OilBlock extends Block {
    public OilBlock(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);
        if (held.isOf(Items.BUCKET)) {
            if (!world.isClient) {
                if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                }
                ItemStack oil = new ItemStack(ModItems.OIL_BUCKET);
                if (!player.getInventory().insertStack(oil)) {
                    player.dropItem(oil, false);
                }
                world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
                world.playSound(null, pos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.PLAYERS, 1.0f, 0.9f);
            }
            return ActionResult.success(world.isClient);
        }
        return ActionResult.PASS;
    }
}
