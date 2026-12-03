package com.kebei.slimecar.entity;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<CarEntity> CAR = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(SlimeCarMod.MOD_ID, "car"),
            EntityType.Builder.create(CarEntity::new, SpawnGroup.MISC)
                    .setDimensions(2.0f, 1.4f)
                    .maxTrackingRange(10)
                    .trackingTickInterval(3)
                    .build("car"));

    public static void register() {
    }
}
