package com.kebei.slimecar.recipe;

import com.kebei.slimecar.SlimeCarMod;
import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.item.SpecialSlimeBlockItem;
import com.kebei.slimecar.part.PartType;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.Set;

/** 组合配方：装好轮胎/引擎/变速箱的特殊粘液块 + 3 根以上特殊的线 → 组合车身。 */
public class AssemblyRecipe extends CustomRecipe {
    public AssemblyRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        int wires = 0;
        Set<PartType> parts = EnumSet.noneOf(PartType.class);

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() == ModItems.SPECIAL_WIRE.get()) {
                wires++;
                continue;
            }
            if (stack.getItem() == ModItems.SPECIAL_SLIME_BLOCK.get()) {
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
    public ItemStack assemble(CraftingContainer container, RegistryAccess access) {
        return new ItemStack(ModItems.CAR_BODY.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SlimeCarMod.ASSEMBLY.get();
    }
}
