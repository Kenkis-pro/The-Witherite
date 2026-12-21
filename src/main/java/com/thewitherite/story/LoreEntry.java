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
    CAVE_JOHNSON("cave_johnson"),
    CAROLINE("caroline"),
    GLADOS("glados"),
    ENRICHMENT_CENTER("enrichment_center"),
    TURRETS("turrets"),
    COMPANION_CUBE("companion_cube"),
    WHEAT_FIELD("wheat_field"),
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

    /**
     * Maps a lore bitmask written before DataVersion 3. Old bits 3 and 11
     * belonged to the removed portal-device entries and are dropped.
     */
    public static int migrateLegacyMask(int mask) {
        int migrated = 0;
        int[][] mapping = {
                {0, APERTURE_1947.ordinal()},
                {1, SHOWER_CURTAINS.ordinal()},
                {2, GELS.ordinal()},
                {4, CAVE_JOHNSON.ordinal()},
                {5, CAROLINE.ordinal()},
                {6, GLADOS.ordinal()},
                {7, ENRICHMENT_CENTER.ordinal()},
                {8, TURRETS.ordinal()},
                {9, COMPANION_CUBE.ordinal()},
                {10, WHEAT_FIELD.ordinal()},
                {12, POTATOS.ordinal()},
                {13, OLD_APERTURE.ordinal()}
        };
        for (int[] pair : mapping) {
            if ((mask & (1 << pair[0])) != 0) {
                migrated |= 1 << pair[1];
            }
        }
        return migrated;
    }
}
