package com.kebei.slimecar.block;

import com.kebei.slimecar.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 石油：地下稀有油藏。空铁桶右键装取 → 石油桶，石油桶右键车即可加油。
 */
public class OilBlock extends Block {
    public OilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                         Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.BUCKET)) {
            if (!level.isClientSide()) {
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                ItemStack oil = new ItemStack(ModItems.OIL_BUCKET);
                if (!player.getInventory().add(oil)) {
                    player.drop(oil, false, net.minecraft.util.Prediction.SERVER_ONLY);
                }
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1.0f, 0.9f);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
