package com.kebei.slimecar;

import com.kebei.slimecar.entity.CarEntity;
import com.kebei.slimecar.network.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;

/**
 * 客户端逻辑（无 Fabric API 依赖）：渲染由 EntityRenderersMixin 注册，按键由 MinecraftClientTickMixin 每帧发送。
 */
public class SlimeCarClient implements ClientModInitializer {
    public static final SlimeCarClient INSTANCE = new SlimeCarClient();

    @Override
    public void onInitializeClient() {
    }

    public static void sendInput(ClientPlayerEntity player, CarEntity car, int mask) {
        car.setInputMask((byte) mask); // 本地立即生效，客户端渲染同步转向
        PacketByteBuf buf = new PacketByteBuf(io.netty.buffer.Unpooled.buffer());
        buf.writeVarInt(car.getId());
        buf.writeByte(mask);
        player.networkHandler.sendPacket(new CustomPayloadC2SPacket(ModNetworking.CAR_INPUT, buf));
    }
}
