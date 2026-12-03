package com.kebei.slimecar.mixin;

import com.kebei.slimecar.entity.CarEntity;
import com.kebei.slimecar.network.ModNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 接收客户端发来的车辆按键包（原版自定义载荷包，不依赖 Fabric API）。
 */
@Mixin(ServerPlayNetworkHandler.class)
public class ServerPlayNetworkHandlerMixin {
    @Shadow
    public ServerPlayerEntity player;

    @Inject(method = "onCustomPayload", at = @At("HEAD"), cancellable = true)
    private void slimecar$onCarInput(CustomPayloadC2SPacket packet, CallbackInfo ci) {
        if (!ModNetworking.CAR_INPUT.equals(packet.getChannel())) {
            return;
        }

        PacketByteBuf data = packet.getData();
        int entityId = data.readVarInt();
        byte mask = data.readByte();

        Entity vehicle = this.player.getVehicle();
        if (vehicle instanceof CarEntity car
                && car.getId() == entityId
                && car.getControllingPassenger() == this.player) {
            car.setInputMask(mask);
        }
        ci.cancel();
    }
}
