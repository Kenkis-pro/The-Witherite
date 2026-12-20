package com.thewitherite.story;

/**
 * The stages of Story Mode, persisted by ordinal in {@link com.thewitherite.world.WitheriteWorldData}.
 *
 * <p>Version 2 of the story (the 1.4 update) inserts {@link #PORTAL_TRIALS}
 * after the opening and {@link #EPILOGUE} before completion. Old saves that
 * stored only the original ordinals are converted by {@link #byLegacyOrdinal(int)}.</p>
 */
public enum StoryStage {
    /** Story mode has not been started in this world. */
    NOT_STARTED,
    /** Non-interactive opening cutscene in the Aperture Science chamber. */
    CUTSCENE,
    /** Take the Handheld Portal Device and link both portals to prove the test. */
    PORTAL_TRIALS,
    /** Stabilize GLaDOS in the deep lab with the four gels, then build the full arsenal. */
    ARSENAL,
    /** Travel to the Witherite Dimension; arriving starts the cascade resonance scene. */
    ENTER_DIMENSION,
    /** Defeat the Storm Star Symbiont and claim the Star of Witherite. */
    DEFEAT_SYMBIONT,
    /** Return to the overworld and craft the Reverse Command Block. */
    CRAFT_REVERSE,
    /** Release the Reverse Wither Storm. */
    SUMMON_REVERSE,
    /** Reach the GLaDOS chamber and switch on the core. */
    ACTIVATE_GLADOS,
    /** Farewell at the broken wheat field. */
    FAREWELL,
    /** One last conversation with GLaDOS before the archive closes. */
    EPILOGUE,
    /** Story complete. */
    COMPLETED;

    public static StoryStage byOrdinal(int ordinal) {
        StoryStage[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return NOT_STARTED;
        }
        return values[ordinal];
    }

    /**
     * Maps the original 10-stage story save format (without PORTAL_TRIALS and
     * EPILOGUE) onto the current stages.
     */
    public static StoryStage byLegacyOrdinal(int ordinal) {
        return switch (ordinal) {
            case 0 -> NOT_STARTED;
            case 1 -> CUTSCENE;
            case 2 -> ARSENAL;
            case 3 -> ENTER_DIMENSION;
            case 4 -> DEFEAT_SYMBIONT;
            case 5 -> CRAFT_REVERSE;
            case 6 -> SUMMON_REVERSE;
            case 7 -> ACTIVATE_GLADOS;
            case 8 -> FAREWELL;
            case 9 -> COMPLETED;
            default -> COMPLETED;
        };
    }

    public StoryStage next() {
        StoryStage[] values = values();
        int next = this.ordinal() + 1;
        return next < values.length ? values[next] : this;
    }
}
