package com.kebei.slimecar.recipe;

import com.google.gson.JsonObject;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.crafting.IRecipeFactory;
import net.minecraftforge.common.crafting.JsonContext;

/**
 * slimecar:assembly 配方工厂。由 assets/slimecar/recipes/_factories.json 声明，
 * Forge 在 loadRecipes 时反射实例化（不能用 preInit 里的 CraftingHelper.register，
 * 那会被随后的 init() 清空）。
 */
public class AssemblyRecipeFactory implements IRecipeFactory {
    @Override
    public IRecipe parse(JsonContext context, JsonObject json) {
        return new AssemblyRecipe();
    }
}
