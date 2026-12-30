package com.kebei.slimecar.mixin;

import com.kebei.slimecar.block.ModBlocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.x 活塞黏性判定写死为 SLIME_BLOCK / HONEY_BLOCK，这里让特殊的粘液块同样具有黏性。
 */
@Mixin(targets = "net.minecraft.world.level.block.piston.PistonStructureResolver")
public class PistonStructureResolverMixin {
    @Inject(method = "isSticky(Lnet/minecraft/world/level/block/state/BlockState;)Z", at = @At("HEAD"), cancellable = true)
    private static void slimecar$makeSpecialSlimeSticky(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (state.is(ModBlocks.SPECIAL_SLIME_BLOCK)) {
            cir.setReturnValue(true);
        }
    }
}
