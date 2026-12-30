package com.kebei.slimecar.network;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** 客户端每 tick 上报一次驾驶按键：车辆实体 id + 按键位掩码。 */
public record CarInputPayload(int entityId, byte mask) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CarInputPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(SlimeCarMod.MOD_ID, "car_input"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CarInputPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, CarInputPayload::entityId,
                    ByteBufCodecs.BYTE, CarInputPayload::mask,
                    CarInputPayload::new);

    @Override
    public CustomPacketPayload.Type<CarInputPayload> type() {
        return TYPE;
    }
}
