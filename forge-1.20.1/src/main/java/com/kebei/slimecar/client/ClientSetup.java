package com.kebei.slimecar.client;

import com.kebei.slimecar.SlimeCarMod;
import com.kebei.slimecar.entity.CarEntity;
import com.kebei.slimecar.network.CarInputPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class ClientSetup {
    private ClientSetup() {
    }

    @Mod.EventBusSubscriber(modid = SlimeCarMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(SlimeCarMod.CAR.get(), CarRenderer::new);
        }
    }

    @Mod.EventBusSubscriber(modid = SlimeCarMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player == null || mc.getConnection() == null) {
                return;
            }
            if (!(player.getVehicle() instanceof CarEntity car) || car.getControllingPassenger() != player) {
                return;
            }
            int mask = 0;
            if (mc.options.keyUp.isDown()) mask |= CarEntity.FORWARD;
            if (mc.options.keyDown.isDown()) mask |= CarEntity.BACK;
            if (mc.options.keyLeft.isDown()) mask |= CarEntity.LEFT;
            if (mc.options.keyRight.isDown()) mask |= CarEntity.RIGHT;
            car.setInputMask((byte) mask);
            CarInputPacket.CHANNEL.sendToServer(new CarInputPacket(car.getId(), (byte) mask));
        }
    }
}
