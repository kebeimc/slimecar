package com.kebei.slimecar.part;

import com.kebei.slimecar.item.ModItems;
import net.minecraft.item.Item;
import net.minecraft.init.Items;
import net.minecraft.util.IStringSerializable;

public enum PartType implements IStringSerializable {
    NONE("none"),
    TIRE("tire"),
    ENGINE("engine"),
    GEARBOX("gearbox");

    private final String name;

    PartType(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public static PartType byName(String name) {
        for (PartType type : values()) {
            if (type.name.equals(name)) {
                return type;
            }
        }
        return NONE;
    }

    public static PartType ofItem(Item item) {
        if (item == ModItems.TIRE) {
            return TIRE;
        }
        if (item == ModItems.ENGINE) {
            return ENGINE;
        }
        if (item == ModItems.GEARBOX) {
            return GEARBOX;
        }
        return NONE;
    }

    public Item toItem() {
        switch (this) {
            case TIRE:
                return ModItems.TIRE;
            case ENGINE:
                return ModItems.ENGINE;
            case GEARBOX:
                return ModItems.GEARBOX;
            default:
                return Items.AIR;
        }
    }

    public String getTranslationKey() {
        return "slimecar.part." + this.name;
    }
}
