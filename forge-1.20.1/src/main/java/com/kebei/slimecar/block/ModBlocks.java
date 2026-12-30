package com.kebei.slimecar.block;

import com.kebei.slimecar.SlimeCarMod;
import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.item.SpecialSlimeBlockItem;
import com.kebei.slimecar.part.PartType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = SlimeCarMod.BLOCKS;

    public static final RegistryObject<Block> SPECIAL_SLIME_BLOCK = BLOCKS.register("special_slime_block", SpecialSlimeBlock::new);
    public static final RegistryObject<Block> OIL_BLOCK = BLOCKS.register("oil_block", OilBlock::new);
    public static final RegistryObject<Block> SLIME_ROAD = BLOCKS.register("slime_road", SlimeRoadBlock::new);
    public static final RegistryObject<Block> SLIME_HIGHWAY = BLOCKS.register("slime_highway", SlimeRoadBlock::new);

    private ModBlocks() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }

    /** 特殊的粘液块：可以装载汽车零件，装载后依然黏住相邻方块（活塞）。 */
    public static class SpecialSlimeBlock extends SlimeBlock {
        public static final EnumProperty<PartType> PART = EnumProperty.create("part", PartType.class);

        public SpecialSlimeBlock() {
            super(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GRASS)
                    .strength(0.4f)
                    .sound(SoundType.SLIME_BLOCK)
                    .noOcclusion());
            this.registerDefaultState(this.stateDefinition.any().setValue(PART, PartType.NONE));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(PART);
        }

        /** Forge：让活塞把它当粘性方块（1.20.1 原版判定写死为粘液块/蜂蜜块）。 */
        @Override
        public boolean isStickyBlock(BlockState state) {
            return true;
        }

        @Override
        public boolean canStickTo(BlockState state, BlockState other) {
            return true;
        }

        @Override
        public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
            PartType part = SpecialSlimeBlockItem.getPart(stack);
            if (part != PartType.NONE) {
                level.setBlock(pos, state.setValue(PART, part), 3);
            }
        }

        @Override
        public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
            List<ItemStack> list = new ArrayList<>();
            list.add(SpecialSlimeBlockItem.createStack(state.getValue(PART)));
            return list;
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            ItemStack stack = player.getItemInHand(hand);
            PartType held = PartType.ofItem(stack.getItem());
            PartType current = state.getValue(PART);

            if (held != PartType.NONE && current == PartType.NONE) {
                if (!level.isClientSide) {
                    level.setBlock(pos, state.setValue(PART, held), 3);
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                    player.displayClientMessage(Component.translatable("slimecar.msg.installed", stack.getHoverName()), true);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }

            if (held == PartType.NONE && current != PartType.NONE && player.isShiftKeyDown()) {
                if (!level.isClientSide) {
                    level.setBlock(pos, state.setValue(PART, PartType.NONE), 3);
                    Block.popResource(level, pos, new ItemStack(current.toItem()));
                    player.displayClientMessage(Component.translatable("slimecar.msg.removed",
                            Component.translatable(current.getTranslationKey())), true);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }

            if (current != PartType.NONE && level.isClientSide) {
                player.displayClientMessage(Component.translatable("slimecar.tooltip.installed",
                        Component.translatable(current.getTranslationKey())), true);
            }
            return InteractionResult.PASS;
        }
    }

    /** 石油：地下稀有油藏，空铁桶右键装成石油桶。 */
    public static class OilBlock extends Block {
        public OilBlock() {
            super(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(0.6f)
                    .sound(SoundType.SLIME_BLOCK)
                    .friction(0.8f)
                    .noOcclusion());
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(Items.BUCKET)) {
                if (!level.isClientSide) {
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                    ItemStack oil = new ItemStack(ModItems.OIL_BUCKET.get());
                    if (!player.getInventory().add(oil)) {
                        player.drop(oil, false);
                    }
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1.0f, 0.9f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.PASS;
        }
    }

    /** 粘液块马路/公路：车开上去提速。 */
    public static class SlimeRoadBlock extends Block {
        public SlimeRoadBlock() {
            super(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
                    .strength(0.8f)
                    .sound(SoundType.SLIME_BLOCK)
                    .friction(0.8f));
        }
    }
}
