package com.kebei.slimecar.network;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/**
 * 车辆输入包的自定义频道（1.12.2 SimpleNetworkWrapper）。
 */
public class ModNetworking {
    public static SimpleNetworkWrapper CHANNEL;

    public static void register() {
        CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(SlimeCarMod.MODID);
        CHANNEL.registerMessage(CarInputMessage.Handler.class, CarInputMessage.class, 0, Side.SERVER);
    }
}
