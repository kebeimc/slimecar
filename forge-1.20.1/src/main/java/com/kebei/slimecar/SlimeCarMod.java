package com.kebei.slimecar;

import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.entity.CarEntity;
import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.network.CarInputPacket;
import com.kebei.slimecar.recipe.AssemblyRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(SlimeCarMod.MOD_ID)
public class SlimeCarMod {
    public static final String MOD_ID = "slimecar";

    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<net.minecraft.world.item.Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<EntityType<CarEntity>> CAR =
            ENTITIES.register("car", () -> EntityType.Builder.<CarEntity>of(CarEntity::new, MobCategory.MISC)
                    .sized(2.0f, 1.4f)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("slimecar:car"));

    public static final RegistryObject<RecipeSerializer<AssemblyRecipe>> ASSEMBLY =
            RECIPES.register("assembly", () -> new SimpleCraftingRecipeSerializer<>(AssemblyRecipe::new));

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public SlimeCarMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ENTITIES.register(modBus);
        RECIPES.register(modBus);
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(net.minecraft.network.chat.Component.translatable("itemGroup.slimecar.main"))
                .icon(() -> new net.minecraft.world.item.ItemStack(ModItems.CAR.get()))
                .displayItems((params, output) -> {
                    output.accept(ModItems.SPECIAL_SLIME_BLOCK.get());
                    output.accept(ModItems.TIRE.get());
                    output.accept(ModItems.ENGINE.get());
                    output.accept(ModItems.GEARBOX.get());
                    output.accept(ModItems.SPECIAL_WIRE.get());
                    output.accept(ModItems.SEAT.get());
                    output.accept(ModItems.FUEL_CAN.get());
                    output.accept(ModItems.OIL_BUCKET.get());
                    output.accept(ModItems.CAR_BODY.get());
                    output.accept(ModItems.OIL_BLOCK.get());
                    output.accept(ModItems.SLIME_ROAD.get());
                    output.accept(ModItems.SLIME_HIGHWAY.get());
                    output.accept(ModItems.CAR.get());
                })
                .build());
        TABS.register(modBus);

        CarInputPacket.init();
    }
}
