package com.kebei.slimecar;

import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.entity.ModEntities;
import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.network.ModNetworking;
import com.kebei.slimecar.recipe.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.minecraft.registry.Registries;

public class SlimeCarMod implements ModInitializer {
    public static final String MOD_ID = "slimecar";

    @Override
    public void onInitialize() {
        // 不装 Fabric API 时，原版注册表在 mod 初始化前已冻结；方块构造需要“侵入式 holder”，注册前先解冻
        RegistryHelper.unfreezeWithIntrusive(Registries.BLOCK);
        RegistryHelper.unfreezeWithIntrusive(Registries.ITEM);
        RegistryHelper.unfreezeWithIntrusive(Registries.ENTITY_TYPE);
        RegistryHelper.unfreeze(Registries.ITEM_GROUP);
        RegistryHelper.unfreeze(Registries.RECIPE_SERIALIZER);

        ModBlocks.register();
        ModItems.register();
        ModEntities.register();
        ModRecipes.register();
        ModNetworking.register();
    }
}
