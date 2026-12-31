package com.kebei.slimecar.item;

import com.kebei.slimecar.SlimeCarMod;
import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.part.PartType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item TIRE = register("tire", new Item(new Item.Settings()));
    public static final Item ENGINE = register("engine", new Item(new Item.Settings()));
    public static final Item GEARBOX = register("gearbox", new Item(new Item.Settings()));
    public static final Item SPECIAL_WIRE = register("special_wire", new Item(new Item.Settings()));
    public static final Item SEAT = register("seat", new Item(new Item.Settings()));
    public static final Item FUEL_CAN = register("fuel_can", new Item(new Item.Settings()));
    public static final Item CAR_BODY = register("car_body", new Item(new Item.Settings()));
    public static final Item OIL_BUCKET = register("oil_bucket", new Item(new Item.Settings().maxCount(16)));
    public static final Item CAR = register("car", new CarItem(new Item.Settings().maxCount(1)));
    public static final Item OIL_BLOCK = register("oil_block",
            new net.minecraft.item.BlockItem(ModBlocks.OIL_BLOCK, new Item.Settings()));
    public static final Item SLIME_ROAD = register("slime_road",
            new net.minecraft.item.BlockItem(ModBlocks.SLIME_ROAD, new Item.Settings()));
    public static final Item SLIME_HIGHWAY = register("slime_highway",
            new net.minecraft.item.BlockItem(ModBlocks.SLIME_HIGHWAY, new Item.Settings()));
    public static final SpecialSlimeBlockItem SPECIAL_SLIME_BLOCK = register("special_slime_block",
            new SpecialSlimeBlockItem(ModBlocks.SPECIAL_SLIME_BLOCK, new Item.Settings()));

    // 创造栏标签：放在第二行（Row.BOTTOM）的 mod 预留槽，避开第一行原版 7 格
    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP,
            new Identifier(SlimeCarMod.MOD_ID, "main"),
            ItemGroup.create(ItemGroup.Row.BOTTOM, 7)
                    .displayName(Text.translatable("itemGroup.slimecar.main"))
                    .icon(() -> new ItemStack(CAR))
                    .entries((displayContext, entries) -> {
                        entries.add(SPECIAL_SLIME_BLOCK);
                        entries.add(TIRE);
                        entries.add(ENGINE);
                        entries.add(GEARBOX);
                        entries.add(SPECIAL_WIRE);
                        entries.add(SEAT);
                        entries.add(FUEL_CAN);
                        entries.add(OIL_BUCKET);
                        entries.add(CAR_BODY);
                        entries.add(OIL_BLOCK);
                        entries.add(SLIME_ROAD);
                        entries.add(SLIME_HIGHWAY);
                        entries.add(CAR);
                    })
                    .build());

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(Registries.ITEM, new Identifier(SlimeCarMod.MOD_ID, name), item);
    }

    public static ItemStack specialSlimeWithPart(PartType part) {
        return SpecialSlimeBlockItem.createStack(part);
    }

    public static void register() {
    }
}
