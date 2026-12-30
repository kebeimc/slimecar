package com.kebei.slimecar.recipe;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class ModRecipes {
    public static final RecipeSerializer<AssemblyRecipe> ASSEMBLY = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER,
            Identifier.fromNamespaceAndPath(SlimeCarMod.MOD_ID, "assembly"),
            new RecipeSerializer<>(AssemblyRecipe.CODEC, AssemblyRecipe.STREAM_CODEC));

    public static void register() {
    }
}
