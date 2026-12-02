package com.nitrolit.cybermine.client;

import com.nitrolit.cybermine.time.TimeDilationState;

public final class TimeDilationClientState {
    private TimeDilationClientState() { }

    public static void update(boolean active, int denominator) {
        TimeDilationState.setSynced(active, denominator);
    }
}
