package com.nitrolit.cybermine.client;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

public final class CyberwareClientState {
    private static final String[] INSTALLED = {"", "", "", ""};
    private static volatile int scripts = 7;
    private static volatile int physicalUpgradeLevel;
    private static volatile int physicalUpgradeKills;
    private static volatile boolean doubleJumpUsed;

    private CyberwareClientState() { }

    public static void setInstalled(String[] values, int scriptCount) {
        setPlayerState(values, scriptCount, physicalUpgradeLevel, physicalUpgradeKills, doubleJumpUsed);
    }

    public static void setPlayerState(String[] values, int scriptCount, int upgradeLevel, int upgradeKills) {
        setPlayerState(values, scriptCount, upgradeLevel, upgradeKills, doubleJumpUsed);
    }

    public static void setPlayerState(String[] values, int scriptCount, int upgradeLevel, int upgradeKills, boolean jumpUsed) {
        for (int i = 0; i < INSTALLED.length; i++) {
            INSTALLED[i] = values != null && i < values.length && values[i] != null ? values[i] : "";
        }
        scripts = Math.max(0, scriptCount);
        physicalUpgradeLevel = Math.max(0, Math.min(1, upgradeLevel));
        physicalUpgradeKills = Math.max(0, Math.min(9, upgradeKills));
        doubleJumpUsed = jumpUsed;
    }

    public static String getInstalledId(int slot) { return INSTALLED[slot]; }
    public static int getScripts() { return scripts; }
    public static int getPhysicalUpgradeLevel() { return physicalUpgradeLevel; }
    public static int getPhysicalUpgradeKills() { return physicalUpgradeKills; }
    public static boolean isDoubleJumpUsed() { return doubleJumpUsed; }

    public static String getInstalledName(int slot) {
        String id = INSTALLED[slot];
        if (id.isEmpty()) return "Пусто";
        Item item = Item.REGISTRY.getObject(new ResourceLocation(id));
        return item == null ? "Пусто" : new net.minecraft.item.ItemStack(item).getDisplayName();
    }
}
