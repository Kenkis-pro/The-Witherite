package com.thewitherite.client;

/** Client cache of whether Christmas mode is currently active. */
public final class ClientHoliday {
    private static volatile boolean active;
    private static volatile String mode = "auto";

    private ClientHoliday() {
    }

    public static void set(String mode, boolean active) {
        ClientHoliday.mode = mode == null ? "auto" : mode;
        ClientHoliday.active = active;
    }

    public static boolean isActive() {
        return active;
    }

    public static String mode() {
        return mode;
    }
}
