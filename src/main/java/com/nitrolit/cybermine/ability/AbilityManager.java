package com.nitrolit.cybermine.ability;

import net.minecraft.entity.player.EntityPlayerMP;

/** Central registry for server-side player abilities. */
public final class AbilityManager {
    private static final DoubleJumpAbility DOUBLE_JUMP = new DoubleJumpAbility();

    private AbilityManager() { }

    public static boolean tryActivateDoubleJump(EntityPlayerMP player) {
        return DOUBLE_JUMP.tryActivate(player);
    }

    /** Returns true when a state transition occurred and should be synchronized. */
    public static boolean tick(EntityPlayerMP player) {
        return DOUBLE_JUMP.tick(player);
    }

    public static boolean isDoubleJumpUsed(EntityPlayerMP player) {
        return DOUBLE_JUMP.isUsed(player);
    }
}
