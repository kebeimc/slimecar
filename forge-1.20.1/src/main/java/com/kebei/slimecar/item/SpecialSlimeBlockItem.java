package com.kebei.slimecar.item;

import com.kebei.slimecar.part.PartType;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;
import java.util.List;

public class SpecialSlimeBlockItem extends BlockItem {
    public SpecialSlimeBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static PartType getPart(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("part")) {
            return PartType.byName(tag.getString("part"));
        }
        return PartType.NONE;
    }

    public static ItemStack createStack(PartType part) {
        ItemStack stack = new ItemStack(ModItems.SPECIAL_SLIME_BLOCK.get());
        if (part != PartType.NONE) {
            stack.getOrCreateTag().putString("part", part.getSerializedName());
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        PartType part = getPart(stack);
        if (part == PartType.NONE) {
            tooltip.add(Component.translatable("slimecar.tooltip.empty").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("slimecar.tooltip.installed",
                    Component.translatable(part.getTranslationKey())).withStyle(ChatFormatting.GRAY));
        }
    }
}
