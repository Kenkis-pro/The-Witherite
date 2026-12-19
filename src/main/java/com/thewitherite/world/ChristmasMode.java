package com.thewitherite.world;

import java.time.LocalDate;

/**
 * Christmas mode setting persisted in {@link WitheriteWorldData}.
 *
 * <ul>
 *     <li>{@link #AUTO} - festive features are active from December 1 to January 6;</li>
 *     <li>{@link #ON} - always active;</li>
 *     <li>{@link #OFF} - never active.</li>
 * </ul>
 */
public enum ChristmasMode {
    AUTO, ON, OFF;

    public static ChristmasMode byId(String id) {
        if (id == null) {
            return AUTO;
        }
        return switch (id.toLowerCase()) {
            case "on" -> ON;
            case "off" -> OFF;
            default -> AUTO;
        };
    }

    public String id() {
        return this.name().toLowerCase();
    }

    /** True when the real-world date falls inside the winter holiday window. */
    public static boolean isSeasonalNow() {
        LocalDate today = LocalDate.now();
        int month = today.getMonthValue();
        int day = today.getDayOfMonth();
        return (month == 12) || (month == 1 && day <= 6);
    }

    public boolean isActive() {
        return switch (this) {
            case ON -> true;
            case OFF -> false;
            case AUTO -> isSeasonalNow();
        };
    }
}
