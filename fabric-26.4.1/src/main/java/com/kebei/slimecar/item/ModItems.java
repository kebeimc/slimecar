package com.kebei.slimecar.item;

import com.kebei.slimecar.SlimeCarMod;
import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.part.PartType;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ModItems {
    public static final Item TIRE = register("tire", new Item(props("tire")));
    public static final Item ENGINE = register("engine", new Item(props("engine")));
    public static final Item GEARBOX = register("gearbox", new Item(props("gearbox")));
    public static final Item SPECIAL_WIRE = register("special_wire", new Item(props("special_wire")));
    public static final Item SEAT = register("seat", new Item(props("seat")));
    public static final Item FUEL_CAN = register("fuel_can", new Item(props("fuel_can")));
    public static final Item CAR_BODY = register("car_body", new Item(props("car_body")));
    public static final Item OIL_BUCKET = register("oil_bucket", new Item(props("oil_bucket").stacksTo(16)));
    public static final Item CAR = register("car", new CarItem(props("car").stacksTo(1)));
    public static final Item OIL_BLOCK = register("oil_block",
            new BlockItem(ModBlocks.OIL_BLOCK, props("oil_block")));
    public static final Item SLIME_ROAD = register("slime_road",
            new BlockItem(ModBlocks.SLIME_ROAD, props("slime_road")));
    public static final Item SLIME_HIGHWAY = register("slime_highway",
            new BlockItem(ModBlocks.SLIME_HIGHWAY, props("slime_highway")));
    public static final SpecialSlimeBlockItem SPECIAL_SLIME_BLOCK = register("special_slime_block",
            new SpecialSlimeBlockItem(ModBlocks.SPECIAL_SLIME_BLOCK, props("special_slime_block")));

    public static final CreativeModeTab GROUP = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(SlimeCarMod.MOD_ID, "main"),
            FabricCreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.slimecar.main"))
                    .icon(() -> new ItemStack(CAR))
                    .displayItems((params, output) -> {
                        output.accept(SPECIAL_SLIME_BLOCK);
                        output.accept(TIRE);
                        output.accept(ENGINE);
                        output.accept(GEARBOX);
                        output.accept(SPECIAL_WIRE);
                        output.accept(SEAT);
                        output.accept(FUEL_CAN);
                        output.accept(OIL_BUCKET);
                        output.accept(CAR_BODY);
                        output.accept(OIL_BLOCK);
                        output.accept(SLIME_ROAD);
                        output.accept(SLIME_HIGHWAY);
                        output.accept(CAR);
                    })
                    .build());

    public static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SlimeCarMod.MOD_ID, name));
    }

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(itemKey(name));
    }

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(BuiltInRegistries.ITEM, itemKey(name), item);
    }

    public static ItemStack specialSlimeWithPart(PartType part) {
        return SpecialSlimeBlockItem.createStack(part);
    }

    public static void register() {
    }
}
