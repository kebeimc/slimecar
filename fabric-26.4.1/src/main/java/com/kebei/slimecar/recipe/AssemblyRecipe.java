package com.kebei.slimecar.recipe;

import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.item.SpecialSlimeBlockItem;
import com.kebei.slimecar.part.PartType;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.Set;

/**
 * 组合配方（工作台）：装好轮胎、引擎、变速箱的特殊粘液块 + 3 根以上的特殊的线 → 组合车身。
 */
public class AssemblyRecipe extends CustomRecipe {
    public static final MapCodec<AssemblyRecipe> CODEC = MapCodec.unit(AssemblyRecipe::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, AssemblyRecipe> STREAM_CODEC =
            StreamCodec.unit(new AssemblyRecipe());

    public AssemblyRecipe() {
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int wires = 0;
        Set<PartType> parts = EnumSet.noneOf(PartType.class);

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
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
    public ItemStack assemble(CraftingInput input) {
        return new ItemStack(ModItems.CAR_BODY);
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.ASSEMBLY;
    }
}
