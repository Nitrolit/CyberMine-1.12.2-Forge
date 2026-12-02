package com.nitrolit.cybermine;

import com.nitrolit.cybermine.entity.EntityCyberwareDealer;
import com.nitrolit.cybermine.network.CyberwareNetwork;
import com.nitrolit.cybermine.proxy.CommonProxy;
import com.nitrolit.cybermine.time.TimeDilationEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;

@Mod(modid = CyberMine.MODID, name = CyberMine.NAME, version = CyberMine.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class CyberMine {
    public static final String MODID = "cybermine";
    public static final String NAME = "CyberMine";
    public static final String VERSION = "0.1.0";

    @Mod.Instance(MODID)
    public static CyberMine INSTANCE;

    @SidedProxy(clientSide = "com.nitrolit.cybermine.proxy.ClientProxy", serverSide = "com.nitrolit.cybermine.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        CyberwareNetwork.init();
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "cyberware_dealer"),
                EntityCyberwareDealer.class, "cyberware_dealer", 1, this, 64, 3, true);
        MinecraftForge.EVENT_BUS.register(com.nitrolit.cybermine.entity.CyberwareDealerEvents.class);
        MinecraftForge.EVENT_BUS.register(new TimeDilationEvents());
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }
}
