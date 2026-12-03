package com.kebei.slimecar.mixin;

import com.kebei.slimecar.block.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.piston.PistonHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.20.1 活塞黏性判定用的是 isOf(Blocks.SLIME_BLOCK)，这里让特殊的粘液块同样具有黏性。
 */
@Mixin(PistonHandler.class)
public class PistonHandlerMixin {
    @Inject(method = "isBlockSticky(Lnet/minecraft/block/BlockState;)Z", at = @At("HEAD"), cancellable = true)
    private static void slimecar$makeSpecialSlimeSticky(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (state.isOf(ModBlocks.SPECIAL_SLIME_BLOCK)) {
            cir.setReturnValue(true);
        }
    }
}
