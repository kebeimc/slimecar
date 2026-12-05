package com.kebei.slimecar.item;

import com.kebei.slimecar.part.PartType;
import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

import java.util.List;

public class SpecialSlimeBlockItem extends ItemBlock {
    public SpecialSlimeBlockItem(Block block) {
        super(block);
    }

    public static PartType getPart(ItemStack stack) {
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt != null && nbt.hasKey("part")) {
            return PartType.byName(nbt.getString("part"));
        }
        return PartType.NONE;
    }

    public static ItemStack createStack(PartType part) {
        ItemStack stack = new ItemStack(ModItems.SPECIAL_SLIME_BLOCK);
        if (part != PartType.NONE) {
            NBTTagCompound nbt = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
            nbt.setString("part", part.getName());
            stack.setTagCompound(nbt);
        }
        return stack;
    }

    @Override
    public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        super.addInformation(stack, world, tooltip, flag);
        PartType part = getPart(stack);
        if (part == PartType.NONE) {
            tooltip.add(I18n.translateToLocalFormatted("slimecar.tooltip.empty"));
        } else {
            tooltip.add(I18n.translateToLocalFormatted("slimecar.tooltip.installed",
                    I18n.translateToLocalFormatted(part.getTranslationKey())));
        }
    }
}
