package com.instanthoppers.config;

public final class ModConfig {
    public enum Mode { INSTANT, FAST, VANILLA }

    /** INSTANT, FAST or VANILLA. */
    public Mode mode = Mode.INSTANT;
    /** Ticks between transfers in FAST mode (0..8). 0 and 1 both mean "every tick". */
    public int transferCooldown = 2;
    /** Logs configuration changes. */
    public boolean debugMode = false;
}
