package com.kebei.slimecar.player;

import com.kebei.slimecar.item.GuideBooks;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;

/**
 * 玩家首次进服（单人/多人通用）时，把《汽车使用指南》《汽车制造指南》放进背包。
 * 用命令标签 slimecar.guide_given 去重，只发一次。
 */
public final class GuideGiver {
    private static final String TAG = "slimecar.guide_given";

    private GuideGiver() {
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            if (player == null || player.entityTags().contains(TAG)) {
                return;
            }
            player.addTag(TAG);
            for (ItemStack book : new ItemStack[]{GuideBooks.usageGuide(), GuideBooks.craftGuide()}) {
                if (!player.getInventory().add(book)) {
                    player.drop(book, false, Prediction.SERVER_ONLY);
                }
            }
        });
    }
}
