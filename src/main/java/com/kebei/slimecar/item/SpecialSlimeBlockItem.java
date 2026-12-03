package com.kebei.slimecar.item;

import com.kebei.slimecar.part.PartType;
import net.minecraft.block.Block;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SpecialSlimeBlockItem extends BlockItem {
    public SpecialSlimeBlockItem(Block block, Settings settings) {
        super(block, settings);
    }

    public static PartType getPart(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        if (nbt != null && nbt.contains("part")) {
            return PartType.byName(nbt.getString("part"));
        }
        return PartType.NONE;
    }

    public static ItemStack createStack(PartType part) {
        ItemStack stack = new ItemStack(ModItems.SPECIAL_SLIME_BLOCK);
        if (part != PartType.NONE) {
            stack.getOrCreateNbt().putString("part", part.asString());
        }
        return stack;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        PartType part = getPart(stack);
        if (part == PartType.NONE) {
            tooltip.add(Text.translatable("slimecar.tooltip.empty"));
        } else {
            tooltip.add(Text.translatable("slimecar.tooltip.installed",
                    Text.translatable(part.getTranslationKey())));
        }
    }
}
