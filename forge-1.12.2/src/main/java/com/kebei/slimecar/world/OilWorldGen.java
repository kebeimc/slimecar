package com.kebei.slimecar.world;

import com.kebei.slimecar.block.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/**
 * 石油油藏生成：1/12 区块，石头层以稀有概率替换出一小团石油。
 * 1.12.2 世界 y ∈ [0,255] 无深板岩，油藏放在 y ∈ [1,21) 的普通石头里。
 */
public class OilWorldGen implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) {
            return;
        }
        if (random.nextInt(12) != 0) {
            return; // 1/12 的区块有油
        }
        int baseX = (chunkX << 4) + random.nextInt(16);
        int baseZ = (chunkZ << 4) + random.nextInt(16);
        int baseY = 1 + random.nextInt(20); // y ∈ [1, 21)
        IBlockState oil = ModBlocks.OIL_BLOCK.getDefaultState();
        IBlockState stone = Blocks.STONE.getDefaultState();
        int size = 3 + random.nextInt(6);
        for (int i = 0; i < size; i++) {
            BlockPos p = new BlockPos(
                    baseX + random.nextInt(3) - 1,
                    baseY + random.nextInt(3) - 1,
                    baseZ + random.nextInt(3) - 1);
            IBlockState cur = world.getBlockState(p);
            if (cur.getBlock() == Blocks.STONE && cur == stone) {
                world.setBlockState(p, oil, 2);
            }
        }
    }
}
