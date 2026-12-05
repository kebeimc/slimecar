package com.kebei.slimecar.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
/**
 * 粘液块马路：车压上去会跑得更快（限速 0.85、加速更强），像铺好的粘液公路。
 */
public class SlimeRoadBlock extends Block {
    public SlimeRoadBlock() {
        super(Material.ROCK, MapColor.LIME);
        this.setHardness(0.8f);
        this.setSoundType(SoundType.SLIME);
        this.setDefaultSlipperiness(0.8f);
    }
}
