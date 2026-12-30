package com.kebei.slimecar;

import com.kebei.slimecar.entity.CarEntity;
import com.kebei.slimecar.entity.ModEntities;
import com.kebei.slimecar.network.CarInputPayload;
import com.kebei.slimecar.render.CarRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;

/** 客户端：注册车辆渲染器，每 tick 采集驾驶按键并发给服务端。 */
public class SlimeCarClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CAR_ID,
                (EntityRendererProvider<CarEntity>) CarRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.getConnection() == null) {
            return;
        }
        if (!(player.getVehicle() instanceof CarEntity car) || car.getControllingPassenger() != player) {
            return;
        }

        int mask = 0;
        if (client.options.keyUp.isDown()) mask |= CarEntity.FORWARD;
        if (client.options.keyDown.isDown()) mask |= CarEntity.BACK;
        if (client.options.keyLeft.isDown()) mask |= CarEntity.LEFT;
        if (client.options.keyRight.isDown()) mask |= CarEntity.RIGHT;

        car.setInputMask((byte) mask); // 本地立即生效，客户端渲染同步转向
        ClientPlayNetworking.send(new CarInputPayload(car.getId(), (byte) mask));
    }
}
