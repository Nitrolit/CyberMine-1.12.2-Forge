package com.nitrolit.cybermine.time;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Map;
import java.util.WeakHashMap;

/** Experimental entity-tick time dilation. Player simulation is deliberately excluded. */
public final class TimeDilationState {
    private static final int[] RATE_DENOMINATORS = {2, 3, 4, 5, 6, 7, 8};
    private static final Map<Entity, Integer> PHASES = new WeakHashMap<>();
    private static volatile boolean active;
    private static volatile int denominator = 2;

    private TimeDilationState() { }

    public static boolean isActive() { return active; }
    public static int getDenominator() { return denominator; }

    public static synchronized void set(boolean enabled, int rateDenominator) {
        active = enabled;
        denominator = normalize(rateDenominator);
        if (!enabled) PHASES.clear();
    }

    public static synchronized int cycleRate() {
        int index = 0;
        for (int i = 0; i < RATE_DENOMINATORS.length; i++) {
            if (RATE_DENOMINATORS[i] == denominator) index = i;
        }
        denominator = RATE_DENOMINATORS[(index + 1) % RATE_DENOMINATORS.length];
        return denominator;
    }

    /** Returns true when this entity's simulation update should be skipped this tick. */
    public static synchronized boolean shouldSkip(Entity entity) {
        if (!active || entity instanceof EntityPlayer) return false;
        int phase = PHASES.containsKey(entity) ? PHASES.get(entity) : 0;
        phase++;
        if (phase >= denominator) {
            PHASES.remove(entity);
            return false;
        }
        PHASES.put(entity, phase);
        return true;
    }

    private static int normalize(int value) {
        for (int supported : RATE_DENOMINATORS) if (supported == value) return value;
        return 2;
    }
}
