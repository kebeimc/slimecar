package com.kebei.slimecar;

import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.entity.ModEntities;
import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.network.ModNetworking;
import com.kebei.slimecar.player.GuideGiver;
import com.kebei.slimecar.recipe.ModRecipes;
import com.kebei.slimecar.world.OilGenerator;
import net.fabricmc.api.ModInitializer;

public class SlimeCarMod implements ModInitializer {
    public static final String MOD_ID = "slimecar";

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModItems.register();
        ModEntities.register();
        ModRecipes.register();
        ModNetworking.register();
        GuideGiver.register();
        OilGenerator.register();
    }
}
