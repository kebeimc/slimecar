package com.kebei.slimecar.part;

import com.kebei.slimecar.item.ModItems;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum PartType implements StringRepresentable {
    NONE("none"),
    TIRE("tire"),
    ENGINE("engine"),
    GEARBOX("gearbox");

    private final String name;

    PartType(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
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
        if (item == ModItems.TIRE.get()) {
            return TIRE;
        }
        if (item == ModItems.ENGINE.get()) {
            return ENGINE;
        }
        if (item == ModItems.GEARBOX.get()) {
            return GEARBOX;
        }
        return NONE;
    }

    public Item toItem() {
        switch (this) {
            case TIRE:
                return ModItems.TIRE.get();
            case ENGINE:
                return ModItems.ENGINE.get();
            case GEARBOX:
                return ModItems.GEARBOX.get();
            default:
                return Items.AIR;
        }
    }

    public String getTranslationKey() {
        return "slimecar.part." + this.name;
    }
}
