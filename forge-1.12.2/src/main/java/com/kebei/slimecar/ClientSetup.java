package com.kebei.slimecar;

import com.kebei.slimecar.entity.CarEntity;
import com.kebei.slimecar.render.CarEntityRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * 客户端专用：注册实体渲染器（仅在客户端分支被调用，服务端不加载本类）。
 */
@SideOnly(Side.CLIENT)
public class ClientSetup {
    public static void registerRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(CarEntity.class, new IRenderFactory<CarEntity>() {
            @Override
            public Render<? super CarEntity> createRenderFor(RenderManager manager) {
                return new CarEntityRenderer(manager);
            }
        });
    }
}
