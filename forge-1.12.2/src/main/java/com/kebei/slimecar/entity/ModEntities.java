package com.kebei.slimecar.entity;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityRegistry;

public class ModEntities {
    public static void register(Object mod) {
        EntityRegistry.registerModEntity(new ResourceLocation(SlimeCarMod.MODID, "car"),
                CarEntity.class, "car", 0, mod, 160, 3, true);
    }
}
