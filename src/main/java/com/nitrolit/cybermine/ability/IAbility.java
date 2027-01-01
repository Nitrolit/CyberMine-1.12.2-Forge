package com.nitrolit.cybermine.ability;

import net.minecraft.entity.player.EntityPlayerMP;

/**
 * Contract for server-authoritative player abilities.
 */
public interface IAbility {
    String getId();

    boolean tryActivate(EntityPlayerMP player);

    boolean tick(EntityPlayerMP player);

    boolean isUsed(EntityPlayerMP player);
}
