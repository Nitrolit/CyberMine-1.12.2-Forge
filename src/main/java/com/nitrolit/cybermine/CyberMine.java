package com.nitrolit.cybermine;

import com.nitrolit.cybermine.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = CyberMine.MODID, name = CyberMine.NAME, version = CyberMine.VERSION,
        acceptedMinecraftVersions = "[1.12.2]")
public class CyberMine {
    public static final String MODID = "cybermine";
    public static final String NAME = "CyberMine";
    public static final String VERSION = "0.1.0";

    @SidedProxy(clientSide = "com.nitrolit.cybermine.proxy.ClientProxy",
            serverSide = "com.nitrolit.cybermine.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }
}
