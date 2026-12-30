package com.kebei.slimecar.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * 粘液块马路：车压上去会跑得更快（限速 0.85、加速更强），像铺好的粘液公路。
 */
public class SlimeRoadBlock extends Block {
    public SlimeRoadBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }
}
