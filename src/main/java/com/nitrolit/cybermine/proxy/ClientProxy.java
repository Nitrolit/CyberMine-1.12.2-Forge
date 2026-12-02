package com.nitrolit.cybermine.proxy;

import com.nitrolit.cybermine.client.ClientDealerEvents;
import com.nitrolit.cybermine.client.ClientEvents;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.lwjgl.input.Keyboard;

public class ClientProxy extends CommonProxy {
    public static final KeyBinding OPEN_MENU = new KeyBinding("key.cybermine.menu", Keyboard.KEY_M, "key.categories.cybermine");
    public static final KeyBinding TOGGLE_TIME_DILATION = new KeyBinding("key.cybermine.time_dilation", Keyboard.KEY_V, "key.categories.cybermine");
    public static final KeyBinding CYCLE_TIME_DILATION_RATE = new KeyBinding("key.cybermine.time_dilation_rate", Keyboard.KEY_B, "key.categories.cybermine");

    @Override
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(OPEN_MENU);
        ClientRegistry.registerKeyBinding(TOGGLE_TIME_DILATION);
        ClientRegistry.registerKeyBinding(CYCLE_TIME_DILATION_RATE);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
        MinecraftForge.EVENT_BUS.register(new ClientDealerEvents());
    }
}
