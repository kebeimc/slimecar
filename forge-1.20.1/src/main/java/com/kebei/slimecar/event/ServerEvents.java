package com.kebei.slimecar.event;

import com.kebei.slimecar.SlimeCarMod;
import com.kebei.slimecar.item.GuideBooks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 首次进服送两本指南书，用命令标签去重。 */
@Mod.EventBusSubscriber(modid = SlimeCarMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ServerEvents {
    private static final String TAG = "slimecar.guide_given";

    private ServerEvents() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.getTags().contains(TAG)) {
            return;
        }
        player.addTag(TAG);
        for (ItemStack book : new ItemStack[]{GuideBooks.usageGuide(), GuideBooks.craftGuide()}) {
            if (!player.getInventory().add(book)) {
                player.drop(book, false);
            }
        }
    }
}
