package com.kebei.slimecar.mixin.client;

import com.kebei.slimecar.SlimeCarClient;
import com.kebei.slimecar.entity.CarEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 每客户端 tick 采集一次驾驶按键，打包发给服务端（替代 Fabric API 的 ClientTickEvents）。
 */
@Mixin(MinecraftClient.class)
public class MinecraftClientTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void slimecar$onTick(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        ClientPlayerEntity player = client.player;
        if (player == null || client.getNetworkHandler() == null) {
            return;
        }
        if (!(player.getVehicle() instanceof CarEntity car) || car.getControllingPassenger() != player) {
            return;
        }

        int mask = 0;
        if (client.options.forwardKey.isPressed()) mask |= CarEntity.FORWARD;
        if (client.options.backKey.isPressed()) mask |= CarEntity.BACK;
        if (client.options.leftKey.isPressed()) mask |= CarEntity.LEFT;
        if (client.options.rightKey.isPressed()) mask |= CarEntity.RIGHT;

        SlimeCarClient.sendInput(player, car, mask);
    }
}
