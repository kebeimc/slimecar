package com.kebei.slimecar.event;

import com.kebei.slimecar.SlimeCarMod;
import com.kebei.slimecar.entity.CarEntity;
import com.kebei.slimecar.item.ModItems;
import com.kebei.slimecar.network.CarInputMessage;
import com.kebei.slimecar.network.ModNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * 客户端逻辑：每 tick 采集驾驶按键发给服务端 + 注册物品模型（替代 Fabric 的客户端 mixin）。
 */
@Mod.EventBusSubscriber(modid = SlimeCarMod.MODID, value = Side.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null || mc.getConnection() == null) {
            return;
        }
        Entity vehicle = player.getRidingEntity();
        if (!(vehicle instanceof CarEntity)) {
            return;
        }
        CarEntity car = (CarEntity) vehicle;
        if (car.getControllingPassenger() != player) {
            return;
        }

        int mask = 0;
        if (mc.gameSettings.keyBindForward.isKeyDown()) {
            mask |= CarEntity.FORWARD;
        }
        if (mc.gameSettings.keyBindBack.isKeyDown()) {
            mask |= CarEntity.BACK;
        }
        if (mc.gameSettings.keyBindLeft.isKeyDown()) {
            mask |= CarEntity.LEFT;
        }
        if (mc.gameSettings.keyBindRight.isKeyDown()) {
            mask |= CarEntity.RIGHT;
        }

        car.setInputMask((byte) mask); // 本地立即生效，客户端渲染同步转向
        ModNetworking.CHANNEL.sendToServer(new CarInputMessage(car.getEntityId(), (byte) mask));
    }

    @SubscribeEvent
    public static void onRegisterModels(ModelRegistryEvent event) {
        for (Item item : ModItems.all()) {
            ModelResourceLocation mrl = new ModelResourceLocation(item.getRegistryName(), "inventory");
            // 必须 registerItemVariants，否则 #inventory 模型不会被 bake，物品栏里显示紫色 missing 方块
            ModelLoader.registerItemVariants(item, mrl);
            ModelLoader.setCustomModelResourceLocation(item, 0, mrl);
        }
    }
}
