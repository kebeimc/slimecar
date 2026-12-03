package com.kebei.slimecar.recipe;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModRecipes {
    public static final SpecialRecipeSerializer<AssemblyRecipe> ASSEMBLY =
            Registry.register(Registries.RECIPE_SERIALIZER,
                    new Identifier(SlimeCarMod.MOD_ID, "assembly"),
                    new SpecialRecipeSerializer<>(AssemblyRecipe::new));

    public static void register() {
    }

    public static RecipeSerializer<?> getAssembly() {
        return ASSEMBLY;
    }
}
