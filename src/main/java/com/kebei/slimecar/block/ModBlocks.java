package com.kebei.slimecar.block;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {
    public static final SpecialSlimeBlock SPECIAL_SLIME_BLOCK = register("special_slime_block",
            new SpecialSlimeBlock(AbstractBlock.Settings.create()
                    .mapColor(MapColor.GREEN)
                    .strength(0.4f)
                    .sounds(BlockSoundGroup.SLIME)
                    .nonOpaque()));

    public static final OilBlock OIL_BLOCK = register("oil_block",
            new OilBlock(AbstractBlock.Settings.create()
                    .mapColor(MapColor.BLACK)
                    .strength(0.6f)
                    .sounds(BlockSoundGroup.SLIME)
                    .slipperiness(0.8f)
                    .nonOpaque()));

    public static final SlimeRoadBlock SLIME_ROAD = register("slime_road",
            new SlimeRoadBlock(AbstractBlock.Settings.create()
                    .mapColor(net.minecraft.block.MapColor.LIME)
                    .strength(0.8f)
                    .sounds(BlockSoundGroup.SLIME)
                    .slipperiness(0.8f)));

    public static final SlimeRoadBlock SLIME_HIGHWAY = register("slime_highway",
            new SlimeRoadBlock(AbstractBlock.Settings.create()
                    .mapColor(net.minecraft.block.MapColor.LIME)
                    .strength(0.8f)
                    .sounds(BlockSoundGroup.SLIME)
                    .slipperiness(0.8f)));

    private static <T extends Block> T register(String name, T block) {
        return Registry.register(Registries.BLOCK, new Identifier(SlimeCarMod.MOD_ID, name), block);
    }

    public static void register() {
    }
}
