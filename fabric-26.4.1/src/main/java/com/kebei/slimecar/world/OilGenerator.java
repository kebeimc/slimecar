package com.kebei.slimecar.world;

import com.kebei.slimecar.block.ModBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * 石油油藏生成：区块生成完成后，按区块种子确定性投放一小团石油（替代 Fabric 世界生成注册）。
 */
public final class OilGenerator {
    private OilGenerator() {
    }

    public static void register() {
        ServerChunkEvents.CHUNK_GENERATE.register(OilGenerator::onChunkGenerate);
    }

    private static void onChunkGenerate(ServerLevel level, LevelChunk chunk) {
        int startX = chunk.getPos().getMinBlockX();
        int startZ = chunk.getPos().getMinBlockZ();
        RandomSource random = RandomSource.create(level.getSeed() ^ chunk.getPos().pack() * 341873128712L);
        if (random.nextInt(12) != 0) {
            return; // 1/12 的区块有油
        }
        int baseX = startX + random.nextInt(16);
        int baseZ = startZ + random.nextInt(16);
        int baseY = -20 + random.nextInt(40); // y ∈ [-20, 20)
        BlockState oil = ModBlocks.OIL_BLOCK.defaultBlockState();
        int size = 3 + random.nextInt(6);
        for (int i = 0; i < size; i++) {
            BlockPos pos = new BlockPos(
                    baseX + random.nextInt(3) - 1,
                    baseY + random.nextInt(3) - 1,
                    baseZ + random.nextInt(3) - 1);
            BlockState current = chunk.getBlockState(pos);
            if (current.is(Blocks.STONE) || current.is(Blocks.DEEPSLATE)) {
                chunk.setBlockState(pos, oil);
            }
        }
    }
}
