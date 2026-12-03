package com.kebei.slimecar.mixin.client;

import com.kebei.slimecar.entity.ModEntities;
import com.kebei.slimecar.render.CarEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.EntityRenderers;
import net.minecraft.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/**
 * 注册实体渲染器（替代 Fabric API 的 EntityRendererRegistry）。
 */
@Mixin(EntityRenderers.class)
public class EntityRenderersMixin {
    @Inject(method = "reloadEntityRenderers", at = @At("RETURN"), cancellable = true)
    private static void slimecar$addRenderer(EntityRendererFactory.Context context,
                                             CallbackInfoReturnable<Map<EntityType<?>, EntityRenderer<?>>> cir) {
        // 原版返回的是不可变 Map，必须复制成可变的再加渲染器，否则 put 抛 UnsupportedOperationException
        Map<EntityType<?>, EntityRenderer<?>> map = new java.util.HashMap<>(cir.getReturnValue());
        map.put(ModEntities.CAR, new CarEntityRenderer(context));
        cir.setReturnValue(java.util.Collections.unmodifiableMap(map));
    }
}
