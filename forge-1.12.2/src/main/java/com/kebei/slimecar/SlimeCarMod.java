package com.kebei.slimecar;

import com.kebei.slimecar.entity.ModEntities;
import com.kebei.slimecar.network.ModNetworking;
import com.kebei.slimecar.world.OilWorldGen;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = SlimeCarMod.MODID, name = "SlimeCar Workshop", version = "0.0.2-alpha")
public class SlimeCarMod {
    public static final String MODID = "slimecar";

    @Mod.Instance(MODID)
    public static SlimeCarMod instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModNetworking.register();
        ModEntities.register(this);
        GameRegistry.registerWorldGenerator(new OilWorldGen(), 0);
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            ClientSetup.registerRenderers();
        }
    }
}
