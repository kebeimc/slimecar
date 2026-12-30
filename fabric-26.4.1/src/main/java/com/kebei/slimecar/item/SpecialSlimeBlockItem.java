package com.kebei.slimecar.item;

import com.kebei.slimecar.part.PartType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class SpecialSlimeBlockItem extends BlockItem {
    public SpecialSlimeBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static PartType getPart(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            var tag = data.copyTag();
            if (tag.contains("part")) {
                return PartType.byName(tag.getStringOr("part", "none"));
            }
        }
        return PartType.NONE;
    }

    public static ItemStack createStack(PartType part) {
        ItemStack stack = new ItemStack(ModItems.SPECIAL_SLIME_BLOCK);
        if (part != PartType.NONE) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack,
                    tag -> tag.putString("part", part.getSerializedName()));
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> builder, TooltipFlag flag) {
        PartType part = getPart(stack);
        if (part == PartType.NONE) {
            builder.accept(Component.translatable("slimecar.tooltip.empty").withStyle(ChatFormatting.GRAY));
        } else {
            builder.accept(Component.translatable("slimecar.tooltip.installed",
                    Component.translatable(part.getTranslationKey())).withStyle(ChatFormatting.GRAY));
        }
    }
}
