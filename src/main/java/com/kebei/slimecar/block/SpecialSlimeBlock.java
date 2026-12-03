package com.kebei.slimecar.block;

import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.part.PartType;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SlimeBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * 特殊的粘液块：可以装载汽车零件，装载后依然像普通粘液块一样粘东西（活塞）。
 */
public class SpecialSlimeBlock extends SlimeBlock {
    public static final EnumProperty<PartType> PART = EnumProperty.of("part", PartType.class);

    public SpecialSlimeBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(PART, PartType.NONE));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(PART);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.onPlaced(world, pos, state, placer, stack);
        PartType part = com.kebei.slimecar.item.SpecialSlimeBlockItem.getPart(stack);
        if (part != PartType.NONE) {
            world.setBlockState(pos, state.with(PART, part), 3);
        }
    }

    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(ModItems.specialSlimeWithPart(state.get(PART)));
        return stacks;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);
        PartType heldPart = PartType.ofItem(held.getItem());
        PartType current = state.get(PART);

        if (heldPart != PartType.NONE && current == PartType.NONE) {
            if (!world.isClient) {
                world.setBlockState(pos, state.with(PART, heldPart), 3);
                if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                }
                player.sendMessage(Text.translatable("slimecar.msg.installed", held.getName()), true);
            }
            return ActionResult.success(world.isClient);
        }

        if (heldPart == PartType.NONE && current != PartType.NONE && player.isSneaking()) {
            if (!world.isClient) {
                world.setBlockState(pos, state.with(PART, PartType.NONE), 3);
                Block.dropStack(world, pos, new ItemStack(current.toItem()));
                player.sendMessage(Text.translatable("slimecar.msg.removed",
                        Text.translatable(current.getTranslationKey())), true);
            }
            return ActionResult.success(world.isClient);
        }

        if (current != PartType.NONE && world.isClient) {
            player.sendMessage(Text.translatable("slimecar.tooltip.installed",
                    Text.translatable(current.getTranslationKey())), true);
        }

        return ActionResult.PASS;
    }
}
