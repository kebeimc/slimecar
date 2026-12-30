package com.kebei.slimecar.network;

import com.kebei.slimecar.entity.CarEntity;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class ModNetworking {
    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(CarInputPayload.TYPE, CarInputPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(CarInputPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            Entity vehicle = player.getVehicle();
            if (vehicle instanceof CarEntity car
                    && car.getId() == payload.entityId()
                    && car.getControllingPassenger() == player) {
                car.setInputMask(payload.mask());
            }
        });
    }
}
