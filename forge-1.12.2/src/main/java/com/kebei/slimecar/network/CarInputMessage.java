package com.kebei.slimecar.network;

import com.kebei.slimecar.entity.CarEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/**
 * 客户端 → 服务端：车辆按键掩码。服务端校验乘坐关系后写入车的 inputMask。
 */
public class CarInputMessage implements IMessage {
    private int entityId;
    private byte mask;

    public CarInputMessage() {
    }

    public CarInputMessage(int entityId, byte mask) {
        this.entityId = entityId;
        this.mask = mask;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeByte(this.mask);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.mask = buf.readByte();
    }

    public static class Handler implements IMessageHandler<CarInputMessage, IMessage> {
        @Override
        public IMessage onMessage(final CarInputMessage msg, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    Entity vehicle = player.getRidingEntity();
                    if (vehicle instanceof CarEntity
                            && vehicle.getEntityId() == msg.entityId
                            && vehicle.getControllingPassenger() == player) {
                        ((CarEntity) vehicle).setInputMask(msg.mask);
                    }
                }
            });
            return null;
        }
    }
}
