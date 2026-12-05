package com.kebei.slimecar.item;

import com.kebei.slimecar.SlimeCarMod;
import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.part.PartType;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.registries.IForgeRegistry;

import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static CreativeTabs TAB;

    public static Item TIRE;
    public static Item ENGINE;
    public static Item GEARBOX;
    public static Item SPECIAL_WIRE;
    public static Item SEAT;
    public static Item FUEL_CAN;
    public static Item CAR_BODY;
    public static Item OIL_BUCKET;
    public static Item CAR;
    public static Item OIL_BLOCK;
    public static Item SLIME_ROAD;
    public static Item SLIME_HIGHWAY;
    public static SpecialSlimeBlockItem SPECIAL_SLIME_BLOCK;

    private static final List<Item> ALL = new ArrayList<Item>();

    public static void register(IForgeRegistry<Item> registry) {
        TAB = new CreativeTabs("slimecar.main") {
            @Override
            public ItemStack getTabIconItem() {
                return new ItemStack(CAR);
            }
        };

        TIRE = make(new Item(), "tire");
        ENGINE = make(new Item(), "engine");
        GEARBOX = make(new Item(), "gearbox");
        SPECIAL_WIRE = make(new Item(), "special_wire");
        SEAT = make(new Item(), "seat");
        FUEL_CAN = make(new Item(), "fuel_can");
        CAR_BODY = make(new Item(), "car_body");
        OIL_BUCKET = make(new Item().setMaxStackSize(16), "oil_bucket");
        CAR = make(new CarItem(), "car");
        OIL_BLOCK = make(new ItemBlock(ModBlocks.OIL_BLOCK), "oil_block");
        SLIME_ROAD = make(new ItemBlock(ModBlocks.SLIME_ROAD), "slime_road");
        SLIME_HIGHWAY = make(new ItemBlock(ModBlocks.SLIME_HIGHWAY), "slime_highway");
        SPECIAL_SLIME_BLOCK = make(new SpecialSlimeBlockItem(ModBlocks.SPECIAL_SLIME_BLOCK), "special_slime_block");

        registry.registerAll(ALL.toArray(new Item[0]));
    }

    private static <T extends Item> T make(T item, String name) {
        item.setRegistryName(SlimeCarMod.MODID, name);
        if (!(item instanceof ItemBlock)) {
            // ItemBlock 的名字跟随方块（tile.xxx），无需单独设置
            item.setUnlocalizedName(SlimeCarMod.MODID + "." + name);
        }
        item.setCreativeTab(TAB);
        ALL.add(item);
        return item;
    }

    public static List<Item> all() {
        return ALL;
    }

    public static ItemStack specialSlimeWithPart(PartType part) {
        return SpecialSlimeBlockItem.createStack(part);
    }
}
