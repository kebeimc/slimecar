package com.kebei.slimecar.recipe;

import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.item.SpecialSlimeBlockItem;
import com.kebei.slimecar.part.PartType;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.Set;

/**
 * 组合配方（工作台）：装好轮胎、引擎、变速箱的特殊粘液块 + 3 根以上的特殊的线 → 组合车身。
 */
public class AssemblyRecipe extends SpecialCraftingRecipe {
    public AssemblyRecipe(Identifier id, CraftingRecipeCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(RecipeInputInventory inventory, World world) {
        int wires = 0;
        Set<PartType> parts = EnumSet.noneOf(PartType.class);

        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.isOf(ModItems.SPECIAL_WIRE)) {
                wires++;
                continue;
            }
            if (stack.isOf(ModItems.SPECIAL_SLIME_BLOCK)) {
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
    public ItemStack craft(RecipeInputInventory inventory, DynamicRegistryManager manager) {
        return new ItemStack(ModItems.CAR_BODY);
    }

    @Override
    public boolean fits(int width, int height) {
        return width * height >= 4;
    }

    @Override
    public ItemStack getOutput(DynamicRegistryManager manager) {
        return new ItemStack(ModItems.CAR_BODY);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ASSEMBLY;
    }
}
