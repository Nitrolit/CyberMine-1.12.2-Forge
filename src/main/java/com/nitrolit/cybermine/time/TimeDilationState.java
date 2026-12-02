package com.nitrolit.cybermine.time;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Experimental entity-tick time dilation. Player simulation is deliberately excluded. */
public final class TimeDilationState {
    private static final Map<Entity, Integer> PHASES = new WeakHashMap<>();
    private static volatile boolean active;
    private static volatile int denominator = 2;
    private static int remainingTicks;
    private static int bankedTicks;
    private static int bankRegenTicks;
    private static UUID ownerId;

    private TimeDilationState() { }

    public static boolean isActive() { return active; }
    public static int getDenominator() { return denominator; }
    public static synchronized int getBankedSeconds() { return bankedTicks / 20; }
    public static synchronized boolean isOwnedBy(UUID id) { return active && id != null && id.equals(ownerId); }

    public static synchronized void activate(int rateDenominator, int durationSeconds, UUID owner) {
        denominator = normalize(rateDenominator);
        remainingTicks = Math.max(1, durationSeconds) * 20 + bankedTicks;
        bankedTicks = 0;
        ownerId = owner;
        active = true;
        PHASES.clear();
    }

    /** Stops early and saves unused dilation time for this system's next activation. */
    public static synchronized void deactivateEarly() {
        if (active) bankedTicks = Math.min(720000, bankedTicks + remainingTicks);
        clearActive();
    }

    private static void clearActive() {
        active = false;
        remainingTicks = 0;
        ownerId = null;
        PHASES.clear();
    }

    /** Called once per server tick. Returns true if the effect expired on this tick. */
    public static synchronized boolean tickServer() {
        if (active) {
            if (--remainingTicks <= 0) {
                clearActive();
                return true;
            }
            return false;
        }
        // Accumulate one second of reserve for every three real-time seconds.
        if (bankedTicks < 720000 && ++bankRegenTicks >= 60) {
            bankedTicks = Math.min(720000, bankedTicks + 20);
            bankRegenTicks = 0;
        }
        return false;
    }

    /** Client receives the authoritative server state through the network. */
    public static synchronized void setSynced(boolean enabled, int rateDenominator, int savedSeconds) {
        active = enabled;
        denominator = normalize(rateDenominator);
        bankedTicks = Math.max(0, Math.min(720000, savedSeconds * 20));
        if (!enabled) {
            remainingTicks = 0;
            ownerId = null;
            PHASES.clear();
        }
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
