package com.thewitherite.story;

/**
 * Entries of the Aperture Archives: an in-game encyclopedia summarizing the
 * Portal lore researched for this update. Each entry is unlocked as the story
 * and Study Mode progress.
 */
public enum LoreEntry {
    APERTURE_1947("aperture_1947"),
    SHOWER_CURTAINS("shower_curtains"),
    GELS("gels"),
    HANDHELD_PORTAL_DEVICE("handheld_portal_device"),
    CAVE_JOHNSON("cave_johnson"),
    CAROLINE("caroline"),
    GLADOS("glados"),
    ENRICHMENT_CENTER("enrichment_center"),
    TURRETS("turrets"),
    COMPANION_CUBE("companion_cube"),
    WHEAT_FIELD("wheat_field"),
    PORTAL_PHYSICS("portal_physics"),
    POTATOS("potatos"),
    OLD_APERTURE("old_aperture");

    private final String id;

    LoreEntry(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public String titleKey() {
        return "lore.witherite." + this.id + ".title";
    }

    public String bodyKey() {
        return "lore.witherite." + this.id + ".body";
    }

    public int bit() {
        return 1 << this.ordinal();
    }

    public static LoreEntry byOrdinal(int ordinal) {
        LoreEntry[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return APERTURE_1947;
        }
        return values[ordinal];
    }
}
