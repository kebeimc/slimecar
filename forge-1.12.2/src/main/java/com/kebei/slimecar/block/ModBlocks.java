package com.kebei.slimecar.block;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraft.block.Block;
import net.minecraftforge.registries.IForgeRegistry;

public class ModBlocks {
    public static SpecialSlimeBlock SPECIAL_SLIME_BLOCK;
    public static OilBlock OIL_BLOCK;
    public static SlimeRoadBlock SLIME_ROAD;
    public static SlimeRoadBlock SLIME_HIGHWAY;

    public static void register(IForgeRegistry<Block> registry) {
        SPECIAL_SLIME_BLOCK = new SpecialSlimeBlock();
        SPECIAL_SLIME_BLOCK.setRegistryName(SlimeCarMod.MODID, "special_slime_block");
        SPECIAL_SLIME_BLOCK.setUnlocalizedName(SlimeCarMod.MODID + ".special_slime_block");

        OIL_BLOCK = new OilBlock();
        OIL_BLOCK.setRegistryName(SlimeCarMod.MODID, "oil_block");
        OIL_BLOCK.setUnlocalizedName(SlimeCarMod.MODID + ".oil_block");

        SLIME_ROAD = new SlimeRoadBlock();
        SLIME_ROAD.setRegistryName(SlimeCarMod.MODID, "slime_road");
        SLIME_ROAD.setUnlocalizedName(SlimeCarMod.MODID + ".slime_road");

        SLIME_HIGHWAY = new SlimeRoadBlock();
        SLIME_HIGHWAY.setRegistryName(SlimeCarMod.MODID, "slime_highway");
        SLIME_HIGHWAY.setUnlocalizedName(SlimeCarMod.MODID + ".slime_highway");

        registry.registerAll(SPECIAL_SLIME_BLOCK, OIL_BLOCK, SLIME_ROAD, SLIME_HIGHWAY);
    }
}
