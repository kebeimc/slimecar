package com.kebei.slimecar.event;

import com.kebei.slimecar.item.GuideBooks;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

/**
 * 玩家首次进服（单人/多人通用）时，把《汽车使用指南》《汽车制造指南》放进背包。
 */
@Mod.EventBusSubscriber(modid = "slimecar")
public class CommonEvents {
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        if (player.getTags().contains("slimecar.guide_given")) {
            return;
        }
        player.addTag("slimecar.guide_given");
        ItemStack[] books = new ItemStack[]{GuideBooks.usageGuide(), GuideBooks.craftGuide()};
        for (ItemStack book : books) {
            if (!player.inventory.addItemStackToInventory(book)) {
                player.dropItem(book, false);
            }
        }
    }
}
