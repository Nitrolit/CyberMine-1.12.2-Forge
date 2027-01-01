package com.nitrolit.cybermine.ability;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

/** Server-authoritative second jump. One extra impulse is available per airtime. */
public final class DoubleJumpAbility implements IAbility {
    private static final String USED_KEY = "CyberMineDoubleJumpUsed";

    @Override
    public String getId() { return "double_jump"; }

    @Override
    public boolean tryActivate(EntityPlayerMP player) {
        if (player == null || player.onGround || isUsed(player)
                || player.isRiding() || player.isElytraFlying()
                || player.isInWater() || player.isInLava()
                || player.isOnLadder() || player.capabilities.isFlying
                || player.isSpectator()) {
            return false;
        }

        NBTTagCompound persisted = getPersisted(player);
        persisted.setBoolean(USED_KEY, true);

        // A controlled upward impulse, distinct from vanilla's grounded jump.
        player.motionY = Math.max(player.motionY, 0.48D);
        player.fallDistance = 0.0F;
        player.velocityChanged = true;
        return true;
    }

    @Override
    public boolean tick(EntityPlayerMP player) {
        if (player == null || !player.onGround || !isUsed(player)) return false;
        getPersisted(player).setBoolean(USED_KEY, false);
        return true;
    }

    @Override
    public boolean isUsed(EntityPlayerMP player) {
        return player != null && getPersisted(player).getBoolean(USED_KEY);
    }

    private static NBTTagCompound getPersisted(EntityPlayerMP player) {
        NBTTagCompound root = player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag("PlayerPersisted");
        root.setTag("PlayerPersisted", persisted);
        return persisted;
    }
}
