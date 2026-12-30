package com.kebei.slimecar.network;

import com.kebei.slimecar.SlimeCarMod;
import com.kebei.slimecar.entity.CarEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** 客户端每 tick 上报一次驾驶按键：车辆实体 id + 按键位掩码。 */
public class CarInputPacket {
    private static final String VERSION = "1";
    public static SimpleChannel CHANNEL;

    private final int entityId;
    private final byte mask;

    public CarInputPacket(int entityId, byte mask) {
        this.entityId = entityId;
        this.mask = mask;
    }

    public static void init() {
        CHANNEL = NetworkRegistry.ChannelBuilder
                .named(SlimeCarMod.id("main"))
                .networkProtocolVersion(() -> VERSION)
                .clientAcceptedVersions(VERSION::equals)
                .serverAcceptedVersions(VERSION::equals)
                .simpleChannel();

        int id = 0;
        CHANNEL.messageBuilder(CarInputPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CarInputPacket::encode)
                .decoder(CarInputPacket::decode)
                .consumerMainThread(CarInputPacket::handle)
                .add();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeByte(this.mask);
    }

    public static CarInputPacket decode(FriendlyByteBuf buf) {
        return new CarInputPacket(buf.readVarInt(), buf.readByte());
    }

    public static void handle(CarInputPacket msg, java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null && player.getVehicle() instanceof CarEntity car
                && car.getId() == msg.entityId && car.getControllingPassenger() == player) {
            car.setInputMask(msg.mask);
        }
        ctx.get().setPacketHandled(true);
    }
}
