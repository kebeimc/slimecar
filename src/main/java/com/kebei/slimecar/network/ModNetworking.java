package com.kebei.slimecar.network;

import com.kebei.slimecar.SlimeCarMod;
import net.minecraft.util.Identifier;

/**
 * 车辆输入包的自定义频道（走原版 CustomPayloadC2SPacket，不依赖 Fabric API）。
 */
public class ModNetworking {
    public static final Identifier CAR_INPUT = new Identifier(SlimeCarMod.MOD_ID, "car_input");

    public static void register() {
    }
}
