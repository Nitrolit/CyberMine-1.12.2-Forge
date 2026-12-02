package com.nitrolit.cybermine.client;

import com.nitrolit.cybermine.time.TimeDilationState;

public final class TimeDilationClientState {
    private TimeDilationClientState() { }

    public static void update(boolean active, int denominator, int bankedSeconds) {
        TimeDilationState.setSynced(active, denominator, bankedSeconds);
    }
}
