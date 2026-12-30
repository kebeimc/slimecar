package com.kebei.slimecar.item;

import com.kebei.slimecar.SlimeCarMod;
import com.kebei.slimecar.block.ModBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = SlimeCarMod.ITEMS;

    public static final RegistryObject<Item> TIRE = ITEMS.register("tire", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ENGINE = ITEMS.register("engine", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GEARBOX = ITEMS.register("gearbox", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SPECIAL_WIRE = ITEMS.register("special_wire", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SEAT = ITEMS.register("seat", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FUEL_CAN = ITEMS.register("fuel_can", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CAR_BODY = ITEMS.register("car_body", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> OIL_BUCKET = ITEMS.register("oil_bucket", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> CAR = ITEMS.register("car", () -> new CarItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> OIL_BLOCK = ITEMS.register("oil_block",
            () -> new BlockItem(ModBlocks.OIL_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> SLIME_ROAD = ITEMS.register("slime_road",
            () -> new BlockItem(ModBlocks.SLIME_ROAD.get(), new Item.Properties()));
    public static final RegistryObject<Item> SLIME_HIGHWAY = ITEMS.register("slime_highway",
            () -> new BlockItem(ModBlocks.SLIME_HIGHWAY.get(), new Item.Properties()));
    public static final RegistryObject<Item> SPECIAL_SLIME_BLOCK = ITEMS.register("special_slime_block",
            () -> new SpecialSlimeBlockItem(ModBlocks.SPECIAL_SLIME_BLOCK.get(), new Item.Properties()));

    private ModItems() {
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
