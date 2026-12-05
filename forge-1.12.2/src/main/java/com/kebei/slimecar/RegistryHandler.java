package com.kebei.slimecar;

import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * 方块 / 物品注册（1.12.2 走 RegistryEvent，方块事件先于物品事件触发）。
 */
@Mod.EventBusSubscriber(modid = SlimeCarMod.MODID)
public class RegistryHandler {
    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        ModBlocks.register(event.getRegistry());
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        ModItems.register(event.getRegistry());
    }
}
