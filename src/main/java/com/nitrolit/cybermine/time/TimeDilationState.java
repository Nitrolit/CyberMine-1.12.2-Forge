package com.nitrolit.cybermine.time;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Map;
import java.util.WeakHashMap;

/** Experimental entity-tick time dilation. Player simulation is deliberately excluded. */
public final class TimeDilationState {
    private static final Map<Entity, Integer> PHASES = new WeakHashMap<>();
    private static volatile boolean active;
    private static volatile int denominator = 2;
    private static int remainingTicks;

    private TimeDilationState() { }

    public static boolean isActive() { return active; }
    public static int getDenominator() { return denominator; }

    public static synchronized void activate(int rateDenominator, int durationSeconds) {
        denominator = normalize(rateDenominator);
        remainingTicks = Math.max(1, durationSeconds) * 20;
        active = true;
        PHASES.clear();
    }

    public static synchronized void deactivate() {
        active = false;
        remainingTicks = 0;
        PHASES.clear();
    }

    /** Called once per server tick. Returns true if the effect expired on this tick. */
    public static synchronized boolean tickServer() {
        if (!active) return false;
        if (--remainingTicks <= 0) {
            deactivate();
            return true;
        }
        return false;
    }

    /** Client receives the authoritative server state through the network. */
    public static synchronized void setSynced(boolean enabled, int rateDenominator) {
        active = enabled;
        denominator = normalize(rateDenominator);
        if (!enabled) PHASES.clear();
    }

    /** Returns true when this entity's simulation update should be skipped this tick. */
    public static synchronized boolean shouldSkip(Entity entity) {
        if (!active || entity instanceof EntityPlayer) return false;
        Integer savedPhase = PHASES.get(entity);
        int phase = savedPhase == null ? 0 : savedPhase;
        phase++;
        if (phase >= denominator) {
            PHASES.remove(entity);
            return false;
        }
        PHASES.put(entity, phase);
        return true;
    }

    private static int normalize(int value) {
        return value >= 2 && value <= 8 ? value : 2;
    }
}
