package com.nitrolit.cybermine.item;

import com.nitrolit.cybermine.CyberMine;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = CyberMine.MODID)
public final class ModItems {
    public static final Item KEREZNIKOV = item("kereznikov", "tooltip.cybermine.nervous_system");
    public static final Item SANDEVISTAN_APOGEE = item("sandevistan_apogee", "tooltip.cybermine.operating_system");
    public static final Item ZETATECH_SANDEVISTAN = item("zetatech_sandevistan", "tooltip.cybermine.operating_system");
    public static final Item MILITECH_SONG = item("militech_song", "tooltip.cybermine.operating_system");
    public static final Item KIROSHI_FATALIST = item("kiroshi_fatalist", "tooltip.cybermine.face");
    public static final Item KIROSHI_SEER = item("kiroshi_seer", "tooltip.cybermine.face");
    public static final Item KIROSHI_ORACLE = item("kiroshi_oracle", "tooltip.cybermine.face");
    public static final Item GORILLA_ARMS = item("electric_gorilla_arms", "tooltip.cybermine.arms");
    public static final Item PROJECTILE_LAUNCH_SYSTEM = item("projectile_launch_system", "tooltip.cybermine.arms");
    public static final Item MONOWIRE = item("monowire", "tooltip.cybermine.arms");
    public static final Item MANTIS_BLADES_MAXTAC = item("mantis_blades_maxtac", "tooltip.cybermine.arms");
    public static final Item CYBERWARE_DEALER_EGG = new CyberwareDealerEgg();

    private ModItems() {
    }

    private static Item item(String registryName, String descriptionKey) {
        return new CyberMineItem(registryName, descriptionKey);
    }

    public static int getSlot(Item item) {
        if (item == KEREZNIKOV) return 0;
        if (item == SANDEVISTAN_APOGEE || item == ZETATECH_SANDEVISTAN || item == MILITECH_SONG) return 1;
        if (item == GORILLA_ARMS || item == PROJECTILE_LAUNCH_SYSTEM || item == MONOWIRE || item == MANTIS_BLADES_MAXTAC) return 2;
        if (item == KIROSHI_FATALIST || item == KIROSHI_SEER || item == KIROSHI_ORACLE) return 3;
        return -1;
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(KEREZNIKOV, SANDEVISTAN_APOGEE, ZETATECH_SANDEVISTAN,
                MILITECH_SONG, KIROSHI_FATALIST, KIROSHI_SEER, KIROSHI_ORACLE, GORILLA_ARMS,
                PROJECTILE_LAUNCH_SYSTEM, MONOWIRE, MANTIS_BLADES_MAXTAC, CYBERWARE_DEALER_EGG);
    }
}
