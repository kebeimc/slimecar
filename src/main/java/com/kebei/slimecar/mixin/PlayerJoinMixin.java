package com.kebei.slimecar.mixin;

import com.kebei.slimecar.item.GuideBooks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 玩家首次进服（单人/多人通用）时，把《汽车使用指南》《汽车制造指南》放进背包。
 */
@Mixin(PlayerManager.class)
public class PlayerJoinMixin {
    @Inject(method = "onPlayerConnect", at = @At("TAIL"))
    private void slimecar$giveGuides(net.minecraft.network.ClientConnection connection,
                                     ServerPlayerEntity player, CallbackInfo ci) {
        if (player.getCommandTags().contains("slimecar.guide_given")) {
            return;
        }
        player.addCommandTag("slimecar.guide_given");
        for (ItemStack book : new ItemStack[]{GuideBooks.usageGuide(), GuideBooks.craftGuide()}) {
            if (!player.getInventory().insertStack(book)) {
                player.dropItem(book, false);
            }
        }
    }
}
