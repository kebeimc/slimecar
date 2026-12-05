package com.kebei.slimecar.recipe;

import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.item.SpecialSlimeBlockItem;
import com.kebei.slimecar.part.PartType;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry.Impl;

import java.util.EnumSet;
import java.util.Set;

/**
 * 组合配方（工作台）：装好轮胎、引擎、变速箱的特殊粘液块 + 3 根以上的特殊的线 → 组合车身。
 */
public class AssemblyRecipe extends Impl<IRecipe> implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        int wires = 0;
        Set<PartType> parts = EnumSet.noneOf(PartType.class);

        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() == ModItems.SPECIAL_WIRE) {
                wires++;
                continue;
            }
            if (stack.getItem() == ModItems.SPECIAL_SLIME_BLOCK) {
                PartType part = SpecialSlimeBlockItem.getPart(stack);
                if (part != PartType.NONE) {
                    parts.add(part);
                }
                continue;
            }
            return false;
        }

        return wires >= 3
                && parts.contains(PartType.TIRE)
                && parts.contains(PartType.ENGINE)
                && parts.contains(PartType.GEARBOX);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        return new ItemStack(ModItems.CAR_BODY);
    }

    @Override
    public boolean canFit(int width, int height) {
        return width * height >= 4;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(ModItems.CAR_BODY);
    }
}
