package com.nitrolit.cybermine.proxy;

import com.nitrolit.cybermine.client.ClientEvents;
import com.nitrolit.cybermine.item.ModItems;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.lwjgl.input.Keyboard;

public class ClientProxy extends CommonProxy {
    public static final KeyBinding OPEN_MENU = new KeyBinding(
            "key.cybermine.menu", Keyboard.KEY_M, "key.categories.cybermine");

    @Override
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(OPEN_MENU);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());

        registerItemModel(ModItems.KEREZNIKOV);
        registerItemModel(ModItems.SANDEVISTAN_APOGEE);
        registerItemModel(ModItems.ZETATECH_SANDEVISTAN);
        registerItemModel(ModItems.MILITECH_SONG);
        registerItemModel(ModItems.KIROSHI_FATALIST);
        registerItemModel(ModItems.KIROSHI_SEER);
        registerItemModel(ModItems.KIROSHI_ORACLE);
        registerItemModel(ModItems.GORILLA_ARMS);
        registerItemModel(ModItems.PROJECTILE_LAUNCH_SYSTEM);
        registerItemModel(ModItems.MONOWIRE);
        registerItemModel(ModItems.MANTIS_BLADES_MAXTAC);
    }

    private static void registerItemModel(net.minecraft.item.Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
