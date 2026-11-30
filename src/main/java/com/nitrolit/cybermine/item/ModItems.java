package com.nitrolit.cybermine.item;

import com.nitrolit.cybermine.CyberMine;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = CyberMine.MODID)
public final class ModItems {
    public static final Item KEREZNIKOV = item("kere znikov", "tooltip.cybermine.operating_system");
    public static final Item SANDEVISTAN_APOGEE = item("sandevistan_apogee", "tooltip.cybermine.operating_system");
    public static final Item ZETATECH_SANDEVISTAN = item("zetatech_sandevistan", "tooltip.cybermine.operating_system");
    public static final Item MILITECH_SONG = item("militech_song", "tooltip.cybermine.operating_system");

    public static final Item KIroshi_FATALIST = item("kiroshi_fatalist", "tooltip.cybermine.face");
    public static final Item KIroshi_SEER = item("kiroshi_seer", "tooltip.cybermine.face");
    public static final Item KIroshi_ORACLE = item("kiroshi_oracle", "tooltip.cybermine.face");

    public static final Item GORILLA_ARMS = item("electric_gorilla_arms", "tooltip.cybermine.arms");
    public static final Item PROJECTILE_LAUNCH_SYSTEM = item("projectile_launch_system", "tooltip.cybermine.arms");
    public static final Item MONOWIRE = item("monowire", "tooltip.cybermine.arms");
    public static final Item MANTIS_BLADES_MAXTAC = item("mantis_blades_maxtac", "tooltip.cybermine.arms");

    private ModItems() {
    }

    private static Item item(String registryName, String descriptionKey) {
        return new CyberMineItem(registryName, descriptionKey);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                KEREZNIKOV,
                SANDEVISTAN_APOGEE,
                ZETATECH_SANDEVISTAN,
                MILITECH_SONG,
                KIroshi_FATALIST,
                KIroshi_SEER,
                KIroshi_ORACLE,
                GORILLA_ARMS,
                PROJECTILE_LAUNCH_SYSTEM,
                MONOWIRE,
                MANTIS_BLADES_MAXTAC
        );
    }
}
