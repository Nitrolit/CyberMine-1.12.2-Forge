package com.nitrolit.cybermine.client;

import com.nitrolit.cybermine.network.CyberwareNetwork;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

public final class CyberwareClientState {
    private static final String[] INSTALLED = {"", "", "", ""};
    private static volatile int scripts = 7;
    private CyberwareClientState() { }
    public static void setInstalled(String[] values, int scriptCount) {
        for (int i = 0; i < INSTALLED.length; i++) INSTALLED[i] = i < values.length ? values[i] : "";
        scripts = Math.max(0, scriptCount);
    }
    public static String getInstalledId(int slot) { return INSTALLED[slot]; }
    public static int getScripts() { return scripts; }
    public static String getInstalledName(int slot) {
        String id = INSTALLED[slot];
        if (id.isEmpty()) return "Пусто";
        Item item = Item.REGISTRY.getObject(new ResourceLocation(id));
        return item == null ? "Пусто" : new net.minecraft.item.ItemStack(item).getDisplayName();
    }
}
