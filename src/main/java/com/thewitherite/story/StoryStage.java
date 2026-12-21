package com.thewitherite.story;

/**
 * The stages of Story Mode, persisted by ordinal in {@link com.thewitherite.world.WitheriteWorldData}.
 *
 * <p>Data version 3 removed the old portal-device test stage. Saves written
 * before that version are converted either from the original 10-stage story
 * format with {@link #byLegacyOrdinal(int)} or from the 12-stage format with
 * {@link #byVersion2Ordinal(int)}.</p>
 */
public enum StoryStage {
    /** Story mode has not been started in this world. */
    NOT_STARTED,
    /** Non-interactive opening cutscene in the Aperture Science chamber. */
    CUTSCENE,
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
     * Maps the original 10-stage story save format (without the portal test,
     * FAREWELL and EPILOGUE) onto the current stages.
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

    /**
     * Maps DataVersion 2 story ordinals (the 12-stage format with the removed
     * portal test stage) onto the current stages.
     */
    public static StoryStage byVersion2Ordinal(int ordinal) {
        return switch (ordinal) {
            case 0 -> NOT_STARTED;
            case 1 -> CUTSCENE;
            case 2, 3 -> ARSENAL;
            case 4 -> ENTER_DIMENSION;
            case 5 -> DEFEAT_SYMBIONT;
            case 6 -> CRAFT_REVERSE;
            case 7 -> SUMMON_REVERSE;
            case 8 -> ACTIVATE_GLADOS;
            case 9 -> FAREWELL;
            case 10 -> EPILOGUE;
            case 11 -> COMPLETED;
            default -> NOT_STARTED;
        };
    }

    public StoryStage next() {
        StoryStage[] values = values();
        int next = this.ordinal() + 1;
        return next < values.length ? values[next] : this;
    }
}
