package com.nitrolit.cybermine.proxy;

import com.nitrolit.cybermine.client.ClientDealerEvents;
import com.nitrolit.cybermine.client.ClientEvents;
import com.nitrolit.cybermine.client.ClientModelRegistry;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.lwjgl.input.Keyboard;

public class ClientProxy extends CommonProxy {
    public static final KeyBinding OPEN_MENU = new KeyBinding("key.cybermine.menu", Keyboard.KEY_M, "key.categories.cybermine");

    @Override
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(OPEN_MENU);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
        MinecraftForge.EVENT_BUS.register(new ClientDealerEvents());
    }
}
