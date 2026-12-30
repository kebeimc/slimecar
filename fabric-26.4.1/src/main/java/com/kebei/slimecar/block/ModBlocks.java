package com.kebei.slimecar.block;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {
    public static final SpecialSlimeBlock SPECIAL_SLIME_BLOCK = register("special_slime_block",
            new SpecialSlimeBlock(props("special_slime_block")
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.4f)
                    .sound(BlockSoundSets.SLIME_BLOCK)
                    .noOcclusion()));

    public static final OilBlock OIL_BLOCK = register("oil_block",
            new OilBlock(props("oil_block")
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(0.6f)
                    .sound(BlockSoundSets.SLIME_BLOCK)
                    .friction(0.8f)
                    .noOcclusion()));

    public static final SlimeRoadBlock SLIME_ROAD = register("slime_road",
            new SlimeRoadBlock(props("slime_road")
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(0.8f)
                    .sound(BlockSoundSets.SLIME_BLOCK)
                    .friction(0.8f)));

    public static final SlimeRoadBlock SLIME_HIGHWAY = register("slime_highway",
            new SlimeRoadBlock(props("slime_highway")
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(0.8f)
                    .sound(BlockSoundSets.SLIME_BLOCK)
                    .friction(0.8f)));

    public static ResourceKey<Block> blockKey(String name) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(SlimeCarMod.MOD_ID, name));
    }

    private static BlockBehaviour.Properties props(String name) {
        return BlockBehaviour.Properties.of().setId(blockKey(name));
    }

    private static <T extends Block> T register(String name, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, blockKey(name), block);
    }

    public static void register() {
    }
}
