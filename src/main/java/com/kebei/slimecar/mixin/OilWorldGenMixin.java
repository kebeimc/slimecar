package com.kebei.slimecar.mixin;

import com.kebei.slimecar.block.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/**
 * 石油油藏生成：在石头层以稀有概率替换出一小团石油（替代 Fabric API 的世界生成注册）。
 */
@Mixin(NoiseChunkGenerator.class)
public class OilWorldGenMixin {
    @Inject(method = "buildSurface(Lnet/minecraft/world/ChunkRegion;Lnet/minecraft/world/gen/StructureAccessor;Lnet/minecraft/world/gen/noise/NoiseConfig;Lnet/minecraft/world/chunk/Chunk;)V",
            at = @At("TAIL"))
    private void slimecar$genOil(ChunkRegion region, StructureAccessor structureAccessor,
                                 NoiseConfig noiseConfig, Chunk chunk, CallbackInfo ci) {
        ChunkPos pos = chunk.getPos();
        Random random = new Random(region.toServerWorld().getSeed() ^ pos.toLong() * 341873128712L);
        if (random.nextInt(12) != 0) {
            return; // 1/12 的区块有油
        }
        int baseX = pos.getStartX() + random.nextInt(16);
        int baseZ = pos.getStartZ() + random.nextInt(16);
        int baseY = -20 + random.nextInt(40); // y ∈ [-20, 20)
        BlockState oil = ModBlocks.OIL_BLOCK.getDefaultState();
        int size = 3 + random.nextInt(6);
        for (int i = 0; i < size; i++) {
            BlockPos p = new BlockPos(
                    baseX + random.nextInt(3) - 1,
                    baseY + random.nextInt(3) - 1,
                    baseZ + random.nextInt(3) - 1);
            BlockState cur = chunk.getBlockState(p);
            if (cur.isOf(Blocks.STONE) || cur.isOf(Blocks.DEEPSLATE)) {
                chunk.setBlockState(p, oil, false);
            }
        }
    }
}
