package com.nitrolit.cybermine.cyberpsychosis;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Server-authoritative, hidden cyberpsychosis progression.
 * No stage, meter, or progression data is sent to the player's HUD.
 */
public final class CyberpsychosisManager {
    private static final String DATA_KEY = "CyberMineCyberpsychosis";
    private static final String STRAIN_KEY = "Strain";
    private static final String STAGE_KEY = "Stage";

    // Initial balancing values. Keep these internal; tune after gameplay testing.
    private static final int STAGE_ONE_THRESHOLD = 10;
    private static final int STAGE_TWO_THRESHOLD = 30;
    private static final int STAGE_THREE_THRESHOLD = 60;

    private CyberpsychosisManager() { }

    /**
     * Records one successfully activated cyberware ability.
     * Failed activation attempts must never add strain.
     *
     * @return true if the hidden stage changed.
     */
    public static boolean recordAbilityUse(EntityPlayerMP player) {
        if (player == null) return false;
        NBTTagCompound data = getData(player);
        int oldStage = getStage(data);
        int strain = Math.max(0, data.getInteger(STRAIN_KEY));
        if (strain < Integer.MAX_VALUE) strain++;
        data.setInteger(STRAIN_KEY, strain);

        int newStage = stageFor(strain);
        if (newStage != oldStage) {
            data.setInteger(STAGE_KEY, newStage);
            return true;
        }
        return false;
    }

    /** Returns the hidden server-side stage (0 means not triggered). */
    public static int getStage(EntityPlayerMP player) {
        return player == null ? 0 : getStage(getData(player));
    }

    /** Returns the hidden strain value for internal balancing and tests only. */
    public static int getStrain(EntityPlayerMP player) {
        return player == null ? 0 : Math.max(0, getData(player).getInteger(STRAIN_KEY));
    }

    private static int getStage(NBTTagCompound data) {
        int stored = data.getInteger(STAGE_KEY);
        int calculated = stageFor(Math.max(0, data.getInteger(STRAIN_KEY)));
        int stage = Math.max(stored, calculated);
        data.setInteger(STAGE_KEY, Math.min(3, stage));
        return Math.min(3, stage);
    }

    private static int stageFor(int strain) {
        if (strain >= STAGE_THREE_THRESHOLD) return 3;
        if (strain >= STAGE_TWO_THRESHOLD) return 2;
        if (strain >= STAGE_ONE_THRESHOLD) return 1;
        return 0;
    }

    private static NBTTagCompound getData(EntityPlayerMP player) {
        NBTTagCompound root = player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag("PlayerPersisted");
        root.setTag("PlayerPersisted", persisted);
        NBTTagCompound data = persisted.getCompoundTag(DATA_KEY);
        persisted.setTag(DATA_KEY, data);
        return data;
    }
}
