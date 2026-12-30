package com.kebei.slimecar.block;

import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.item.SpecialSlimeBlockItem;
import com.kebei.slimecar.part.PartType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 特殊的粘液块：可以装载汽车零件，装载后依然像普通粘液块一样粘东西（活塞）。
 */
public class SpecialSlimeBlock extends SlimeBlock {
    public static final EnumProperty<PartType> PART = EnumProperty.create("part", PartType.class);

    public SpecialSlimeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PART, PartType.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PART);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        PartType part = SpecialSlimeBlockItem.getPart(stack);
        if (part != PartType.NONE) {
            level.setBlock(pos, state.setValue(PART, part), 3);
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(ModItems.specialSlimeWithPart(state.getValue(PART)));
        return stacks;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                         Player player, InteractionHand hand, BlockHitResult hit) {
        PartType heldPart = PartType.ofItem(stack.getItem());
        PartType current = state.getValue(PART);

        if (heldPart != PartType.NONE && current == PartType.NONE) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(PART, heldPart), 3);
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                player.sendOverlayMessage(Component.translatable("slimecar.msg.installed", stack.getHoverName()));
            }
            return InteractionResult.SUCCESS;
        }

        if (heldPart == PartType.NONE && current != PartType.NONE && player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(PART, PartType.NONE), 3);
                Block.popResource(level, pos, new ItemStack(current.toItem()));
                player.sendOverlayMessage(Component.translatable("slimecar.msg.removed",
                        Component.translatable(current.getTranslationKey())));
            }
            return InteractionResult.SUCCESS;
        }

        if (current != PartType.NONE && level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable("slimecar.tooltip.installed",
                    Component.translatable(current.getTranslationKey())));
        }

        return InteractionResult.PASS;
    }
}
