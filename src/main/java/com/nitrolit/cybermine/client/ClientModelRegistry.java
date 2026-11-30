package com.nitrolit.cybermine.client;

import com.nitrolit.cybermine.CyberMine;
import com.nitrolit.cybermine.item.ModItems;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = CyberMine.MODID, value = Side.CLIENT)
public final class ClientModelRegistry {
    private ClientModelRegistry() {
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        register(ModItems.KEREZNIKOV);
        register(ModItems.SANDEVISTAN_APOGEE);
        register(ModItems.ZETATECH_SANDEVISTAN);
        register(ModItems.MILITECH_SONG);
        register(ModItems.KIROSHI_FATALIST);
        register(ModItems.KIROSHI_SEER);
        register(ModItems.KIROSHI_ORACLE);
        register(ModItems.GORILLA_ARMS);
        register(ModItems.PROJECTILE_LAUNCH_SYSTEM);
        register(ModItems.MONOWIRE);
        register(ModItems.MANTIS_BLADES_MAXTAC);
    }

    private static void register(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
