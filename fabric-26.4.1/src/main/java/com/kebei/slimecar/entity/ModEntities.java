package com.kebei.slimecar.entity;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final Identifier CAR_ID = Identifier.fromNamespaceAndPath(SlimeCarMod.MOD_ID, "car");

    public static final EntityType<CarEntity> CAR = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            CAR_ID,
            EntityType.Builder.of(CarEntity::new, MobCategory.MISC)
                    .sized(2.0f, 1.4f)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, CAR_ID)));

    public static void register() {
    }
}
